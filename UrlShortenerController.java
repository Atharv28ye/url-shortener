import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
public class UrlShortenerController {

    @Autowired
    private UrlShortenerService service;

    @PostMapping("/shorten")
    public ResponseEntity<?> shorten(@RequestBody Map<String, String> req) {
        try {
            String longUrl = req.get("longUrl");
            String customAlias = req.get("customAlias"); // optional
            if (longUrl == null || longUrl.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Missing 'longUrl'"));
            }

            String shortCode = service.shortenUrl(longUrl, customAlias);
            return ResponseEntity.ok(Map.of("shortUrl", "http://localhost:8080/" + shortCode));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{code}")
    public ResponseEntity<?> redirect(@PathVariable String code) {
        return service.getMapping(code)
                .map(mapping -> {
                    service.incrementAccess(mapping);
                    return ResponseEntity.status(302).location(URI.create(mapping.getLongUrl())).build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stats/{code}")
    public ResponseEntity<?> stats(@PathVariable String code) {
        return service.getMapping(code)
                .map(mapping -> ResponseEntity.ok(Map.of(
                        "longUrl", mapping.getLongUrl(),
                        "createdAt", mapping.getCreatedAt(),
                        "accessCount", mapping.getAccessCount()
                )))
                .orElse(ResponseEntity.notFound().build());
    }
}
