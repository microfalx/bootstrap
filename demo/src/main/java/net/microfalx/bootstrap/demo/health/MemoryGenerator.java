package net.microfalx.bootstrap.demo.health;

import lombok.extern.slf4j.Slf4j;
import net.microfalx.jvm.VirtualMachineMetrics;
import net.microfalx.jvm.model.VirtualMachine;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

import static net.microfalx.lang.FormatterUtils.*;

@Component
@Slf4j
public class MemoryGenerator extends AbstractGenerator {

    private final Collection<MemoryBlock> blocks = new LinkedBlockingQueue<>();
    private final AtomicInteger resetCounterAt = new AtomicInteger();
    private final AtomicInteger resetCounter = new AtomicInteger();

    @Scheduled(fixedRate = 30_000)
    public void run() {
        if (random.nextFloat() < 0.3) return;
        blocks.add(new MemoryBlock());
        checkReset();
        printMemoryUsage();
    }

    private void checkReset() {
        if (resetCounterAt.get() == 0) {
            resetCounterAt.set(50 + random.nextInt(50));
        } else if (resetCounterAt.get() == resetCounter.get()) {
            blocks.clear();
            resetCounter.set(0);
        } else {
            blocks.clear();
            resetCounter.set(0);
        }
        resetCounter.incrementAndGet();
    }

    private void printMemoryUsage() {
        VirtualMachineMetrics jvmMetrics = VirtualMachineMetrics.get();
        VirtualMachine jvm = VirtualMachine.get();
        long usedBlocks = blocks.stream().mapToLong(mb -> mb.data.length).sum();
        LOGGER.info("Generate report: CPU={}/{}, Memory: Heap={}/{} -> Tenured={}/{}, Blocks={}/{}",
                formatPercent(jvmMetrics.getAverageCpuSinceStartup()),
                formatPercent(jvm.getProcess().getCpuTotal()),
                formatBytes(jvmMetrics.getHeapMemoryAverageSinceStartup()),
                formatBytes(jvm.getHeapUsedMemory()),
                formatBytes(jvmMetrics.getTenuredMemoryAverageSinceStartup()),
                formatBytes(jvm.getTenuredMemoryPool().getUsed()),
                formatBytes(usedBlocks),
                formatCount(blocks.size()));
    }

    private static class MemoryBlock {

        private final byte[] data;

        public MemoryBlock() {

            int size = ThreadLocalRandom.current().nextInt(500_000, 5_000_000);
            data = new byte[size];
            ThreadLocalRandom.current().nextBytes(data);
        }
    }
}
