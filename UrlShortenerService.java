import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UrlShortenerService {

    @Autowired
    private UrlMappingRepository repository;

    public String shortenUrl(String longUrl, String customAlias) {
        String code = (customAlias != null && !customAlias.isEmpty()) ? customAlias : UUID.randomUUID().toString().substring(0, 6);

        if (repository.existsById(code)) {
            throw new RuntimeException("Short code already exists");
        }

        UrlMapping mapping = new UrlMapping(code, longUrl);
        repository.save(mapping);
        return code;
    }

    public Optional<UrlMapping> getMapping(String code) {
        return repository.findById(code);
    }

    public void incrementAccess(UrlMapping mapping) {
        mapping.setAccessCount(mapping.getAccessCount() + 1);
        repository.save(mapping);
    }
}
