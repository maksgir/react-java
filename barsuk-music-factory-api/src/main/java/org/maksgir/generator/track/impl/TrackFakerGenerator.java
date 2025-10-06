package org.maksgir.generator.track.impl;

import com.github.javafaker.Faker;
import org.maksgir.factory.TrackFactory;
import org.maksgir.generator.track.abs.ATrackGenerator;

import java.util.Locale;

public class TrackFakerGenerator extends ATrackGenerator {

    private final Faker faker;

    public TrackFakerGenerator(TrackFactory trackFactory) {
        super(trackFactory);
        this.faker = new Faker(new Locale("en-US"));
    }

    @Override
    protected String generateTitle() {
        return faker.music().instrument() + " " + faker.lorem().word();
    }

    @Override
    protected String generateArtistName() {
        return faker.artist().name();
    }

    @Override
    protected String generateAlbumName() {
        return faker.lorem().word() + " Sessions";
    }

    @Override
    protected String generateRecordLabel() {
        return faker.company().name() + " Records";
    }

    @Override
    protected String generateLanguage() {
        String[] languages = {"en", "es", "fr", "de", "it", "pt", "ru", "ja", "ko", "zh"};
        return languages[random.nextInt(languages.length)];
    }

    @Override
    protected String generateFeaturedArtist() {
        return faker.artist().name();
    }
}


