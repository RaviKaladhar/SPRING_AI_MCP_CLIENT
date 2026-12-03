package com.project.springAIClient.video;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.IOException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/videos")
@CrossOrigin(origins = "http://localhost:5173", exposedHeaders = {"Accept-Ranges", "Content-Range", "Content-Length"})
public class VideoController {
    private final VideoCatalog catalog;
    private final IngestionWorker worker;
    private final VideoChatService chat;

    public VideoController(VideoCatalog catalog, IngestionWorker worker, VideoChatService chat) {
        this.catalog = catalog;
        this.worker = worker;
        this.chat = chat;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VideoCatalog.Status> upload(@RequestParam("file") MultipartFile file) throws IOException {
        var video = catalog.save(file);
        var id = video.status().videoId();
        try {
            worker.process(id, video.file());
        } catch (TaskRejectedException ex) {
            String message = "The processing queue is full. Try uploading again later.";
            catalog.finish(id, message);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, message, ex);
        }
        return ResponseEntity.accepted().body(video.status());
    }

    @GetMapping("/{videoId}/status")
    public VideoCatalog.Status status(@PathVariable String videoId) {
        return catalog.get(videoId).status();
    }

    @GetMapping("/{videoId}/stream")
    public ResponseEntity<Resource> stream(@PathVariable String videoId, @RequestHeader HttpHeaders headers) throws IOException {
        var video = catalog.get(videoId);
        var resource = new FileSystemResource(video.file());
        long length = resource.contentLength();
        var type = MediaType.parseMediaType(video.mediaType());
        if (!headers.containsHeader(HttpHeaders.RANGE)) {
            return ResponseEntity.ok().header(HttpHeaders.ACCEPT_RANGES, "bytes").contentType(type)
                    .contentLength(length).body(resource);
        }
        try {
            if (headers.getRange().isEmpty()) throw new IllegalArgumentException("Empty range");
            HttpRange.toResourceRegions(headers.getRange(), resource);
            // MVC negotiates 206 and writes one or more ResourceRegions from the seekable file.
            return ResponseEntity.ok().contentType(type).body(resource);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                    .header(HttpHeaders.CONTENT_RANGE, "bytes */" + length).build();
        }
    }

    public record Question(@NotBlank(message = "Enter a question.")
                           @Size(max = 5000, message = "Use 5,000 characters or fewer.") String question) {}
    public record Answer(String answer) {}

    @PostMapping("/{videoId}/chat")
    public Answer chat(@PathVariable String videoId, @RequestBody @Valid Question request) {
        return new Answer(chat.answer(videoId, request.question()));
    }
}
