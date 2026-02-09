package org.maksgir.analytics.spliterator;

import org.maksgir.dao.domain.PlaybackEvent;

import java.util.List;
import java.util.Spliterator;
import java.util.function.Consumer;

public class PlaybackEventSpliterator implements Spliterator<PlaybackEvent> {
    private static final int MIN_SPLIT_BATCH = 10_000; // tuneable chunk size

    private final List<PlaybackEvent> source;
    private int currentIndex;
    private final int fence;

    public PlaybackEventSpliterator(List<PlaybackEvent> source) {
        this(source, 0, source != null ? source.size() : 0);
    }

    private PlaybackEventSpliterator(List<PlaybackEvent> source, int start, int fence) {
        this.source = source;
        this.currentIndex = start;
        this.fence = fence;
    }

    @Override
    public boolean tryAdvance(Consumer<? super PlaybackEvent> action) {
        if (currentIndex < fence) {
            action.accept(source.get(currentIndex++));
            return true;
        }
        return false;
    }

    @Override
    public Spliterator<PlaybackEvent> trySplit() {
        int remaining = fence - currentIndex;
        if (remaining <= MIN_SPLIT_BATCH) {
            return null;
        }
        int mid = currentIndex + remaining / 2;
        Spliterator<PlaybackEvent> split = new PlaybackEventSpliterator(source, currentIndex, mid);
        currentIndex = mid;
        return split;
    }

    @Override
    public long estimateSize() {
        return fence - currentIndex;
    }

    @Override
    public int characteristics() {
        return Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.IMMUTABLE | Spliterator.SIZED | Spliterator.SUBSIZED;
    }
}


