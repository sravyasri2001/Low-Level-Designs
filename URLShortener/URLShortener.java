import java.util.*;
class Url {
    private String originalUrl;
    private String shortCode;
    Url(String originalUrl, String shortCode) {
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
    }
    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }
}

class Base62Encoder {
    private static final String BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    public static String encode(long id) {
        StringBuilder sb = new StringBuilder();
        while (id > 0) {
            sb.append(BASE62.charAt((int) id % 62));
            id /= 62;
        }
        return sb.reverse().toString();
    }

    public long decode(String shortCode) {
        long id = 0;
        for(char c : shortCode.toCharArray()) {
            id = id * 62 + BASE62.indexOf(c);
        }
        return id;
    }
}

interface URLRepository {
    boolean save(Url url);
    Url findByShortCode(String shortCode);
}

class InMemoryUrlRepository implements URLRepository {
    private Map<String, Url> storage = new HashMap<>();
    @Override
    public boolean save(Url url) {
        storage.put(url.getShortCode(), url);
        return true;
    }

    @Override
    public Url findByShortCode(String shortCode) {
        return storage.get(shortCode);
    }
}
public class URLShortener {
    private URLRepository urlRepository;
    private final Base62Encoder encoder;
    private long counter = 1;

    public URLShortener(URLRepository urlRepository, Base62Encoder encoder) {
        this.urlRepository = urlRepository;
        this.encoder = encoder;
    }

    public Url shortenUrl(String originalUrl) {
        String shortCode = encoder.encode(counter++);
        Url url = new Url(originalUrl, shortCode);
        urlRepository.save(url);
        return url;
    }

    public String getOriginalUrl(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode);
        return url != null ? url.getOriginalUrl() : null;
    }
}
