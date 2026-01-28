package in.co.princesingh.athlyx.userprofile.controller;

import java.nio.file.Files;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.co.princesingh.athlyx.userprofile.service.ProfileImageService;

@RestController
@RequestMapping("/media")
public class MediaController {

    private final ProfileImageService profileImageService;

    public MediaController(ProfileImageService profileImageService) {
        this.profileImageService = profileImageService;
    }

    @GetMapping("/profile-photos/{filename:.+}")  //it is a content serving api which directly serves image bytes. Hence no need to use axios as its not jsoon data it will be directly used in img tag of jsx by putting the url
    public ResponseEntity<Resource> getProfileImage(@PathVariable String filename) {

        Resource resource = profileImageService.loadProfileImage(filename);

        String contentType = "application/octet-stream";

        try {
            contentType = Files.probeContentType(resource.getFile().toPath());
        } catch (Exception ignored) {}

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                .body(resource);
    }

}
