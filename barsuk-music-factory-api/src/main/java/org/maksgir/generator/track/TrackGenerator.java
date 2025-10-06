package org.maksgir.generator.track;

import org.maksgir.dao.domain.Track;

import java.util.List;

public interface TrackGenerator {
    Track generate();
    List<Track> generate(int count);
}
