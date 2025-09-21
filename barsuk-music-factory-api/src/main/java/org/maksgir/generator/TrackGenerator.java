package org.maksgir.generator;

import org.maksgir.dao.domain.Track;

import java.util.List;

public interface TrackGenerator {
    Track generate();
    List<Track> generate(int count);
}
