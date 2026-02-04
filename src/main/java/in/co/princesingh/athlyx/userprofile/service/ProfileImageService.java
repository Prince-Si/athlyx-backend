package in.co.princesingh.athlyx.userprofile.service;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import in.co.princesingh.athlyx.common.exception.FileResourceNotFoundException;
import in.co.princesingh.athlyx.common.exception.InvalidFilePathException;

//@Service
//public class ProfileImageService {
//
//    @Value("${file.upload-dir}")
//    private String uploadDir;
//
//    public Resource loadProfileImage(String filename) {
//        try {
//            Path filePath = Path.of(uploadDir).resolve(filename).normalize();
//            Resource resource = new UrlResource(filePath.toUri());
//
//            if (!resource.exists()) {
//                throw new RuntimeException("File not found: " + filename);
//            }
//
//            return resource;
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to load file", e);
//        }
//    }
//}


@Service
public class ProfileImageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    public Resource loadProfileImage(String filename) {

        try {
            Path uploadPath = Path.of(uploadDir).toAbsolutePath().normalize();
            Path filePath = uploadPath.resolve(filename).normalize();

            //Prevent directory traversal
            if (!filePath.startsWith(uploadPath)) {
                throw new InvalidFilePathException();
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new FileResourceNotFoundException(filename);
            }

            return resource;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load file", e);
        }
    }
}

