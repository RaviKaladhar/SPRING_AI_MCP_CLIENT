package com.project.springAIClient.video;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VideoCatalog {
    public enum State { PROCESSING, READY, FAILED }
    @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
    public record Status(String videoId, State status, String errorMessage) {}
    record Video(Path file, String mediaType, Status status) {}

    private static final Map<String, String> TYPES = Map.of(
            "mp4", "video/mp4", "m4v", "video/mp4", "mov", "video/quicktime",
            "webm", "video/webm", "mkv", "video/x-matroska", "avi", "video/x-msvideo",
            "mpeg", "video/mpeg", "mpg", "video/mpeg", "ogv", "video/ogg");
    private final Map<String, Video> videos = new ConcurrentHashMap<>();
    private final Path storage;

    public VideoCatalog(@Value("${video.storage.path}") Path storage) {
        this.storage = storage.toAbsolutePath().normalize();
    }

    Video save(MultipartFile upload) throws IOException {
        if (upload.isEmpty()) throw new IllegalArgumentException("Video file is empty");
        String name = upload.getOriginalFilename();
        int dot = name == null ? -1 : name.lastIndexOf('.');
        String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!TYPES.containsKey(ext)) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Unsupported video extension");
        String id = UUID.randomUUID().toString();
        Path file = Files.createDirectories(storage).resolve(id + "." + ext);
        Files.createFile(file);
        try (var in = upload.getInputStream(); var out = Files.newOutputStream(file)) {
            in.transferTo(out);
        } catch (IOException e) {
            Files.deleteIfExists(file);
            throw e;
        }
        Video video = new Video(file, TYPES.get(ext), new Status(id, State.PROCESSING, null));
        videos.put(id, video);
        return video;
    }

    Video get(String id) {
        Video video = videos.get(id);
        if (video == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown video");
        return video;
    }

    void finish(String id, String error) {
        videos.computeIfPresent(id, (key, video) -> new Video(video.file(), video.mediaType(),
                new Status(key, error == null ? State.READY : State.FAILED, error)));
    }
}
