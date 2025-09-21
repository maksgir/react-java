package org.maksgir.factory;

import org.maksgir.dao.domain.Track;
import org.maksgir.factory.dto.TrackRequest;

public interface TrackFactory {
    Track create(TrackRequest request);
}
