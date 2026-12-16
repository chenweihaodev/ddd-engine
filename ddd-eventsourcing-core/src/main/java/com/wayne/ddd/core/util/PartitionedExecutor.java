package com.wayne.ddd.core.util;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class PartitionedExecutor {

    private final ExecutorService[] partitions;

    public PartitionedExecutor(int nPartitions, String threadNamePrefix) {
        this.partitions = new ExecutorService[nPartitions];
        for (int i = 0; i < nPartitions; i++) {
            final int partitionIndex = i;
            this.partitions[i] = Executors.newSingleThreadExecutor(new ThreadFactory() {
                private final AtomicInteger counter = new AtomicInteger(0);
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, threadNamePrefix + "_" + partitionIndex + "_" + counter.incrementAndGet());
                    t.setDaemon(true);
                    return t;
                }
            });
        }
    }

    public <T> CompletableFuture<T> supplyAsync(PartitionedSupplier<T> supplier) {
        Executor executor = partitions[getPartition(supplier.getPartitionKey())];
        return CompletableFuture.supplyAsync(supplier, executor);
    }

    public void shutdown() {
        for (ExecutorService partition : partitions) {
            partition.shutdown();
        }
    }

    private int getPartition(String partitionKey) {
        return (partitionKey.hashCode() & Integer.MAX_VALUE) % partitions.length;
    }

    public static abstract class PartitionedSupplier<T> implements Supplier<T> {
        public abstract String getPartitionKey();
    }
}
