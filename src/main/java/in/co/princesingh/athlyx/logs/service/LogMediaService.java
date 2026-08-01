package in.co.princesingh.athlyx.logs.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import in.co.princesingh.athlyx.common.exception.EmptyFileException;
import in.co.princesingh.athlyx.logs.entities.Log;
import in.co.princesingh.athlyx.logs.entities.LogMedia;
import in.co.princesingh.athlyx.logs.enums.MediaType;
import in.co.princesingh.athlyx.logs.repository.LogMediaRepository;
import in.co.princesingh.athlyx.logs.repository.LogRepository;
import jakarta.transaction.Transactional;

@Service
public class LogMediaService {
	@Value("${file.log-media-upload-dir}")
	private String uploadDir;

	@Value("${file.log-media-public-url}")
	private String publicUrl;

	private LogRepository logRepository;
	private LogMediaRepository logMediaRepository;

	public LogMediaService(LogRepository logRepository,
			LogMediaRepository logMediaRepository) {
		this.logRepository = logRepository;
		this.logMediaRepository = logMediaRepository;
	}

	@Transactional
	public void upload(Long logId, List<MultipartFile> files) throws Exception {

		if (files == null || files.isEmpty()) {
			throw new EmptyFileException();
		}
		
		System.out.println("Files count = " + files.size());
		Log log = logRepository.findById(logId).orElseThrow(() -> new RuntimeException("Error occured log not found.")); // .orElseThrow(()
																															// ->
																															// new
																															// LogNotFoundException(logId));

		MediaType mediaType = detectMediaType(files);

		validateRules(mediaType, files, logId);

		for (MultipartFile file : files) {
			saveMedia(log, file, mediaType);
		}
	}

	private MediaType detectMediaType(List<MultipartFile> files) {

		boolean hasVideo = false;
		boolean hasPhoto = false;

		for (MultipartFile file : files) {
			String type = file.getContentType();

			if (type.startsWith("video/"))
				hasVideo = true;
			else if (type.startsWith("image/"))
				hasPhoto = true;
			else
				throw new RuntimeException("Invalid file type exception."); // throw new InvalidFileTypeException(type);
		}

		if (hasVideo && hasPhoto) {
			throw new RuntimeException("Cannot mix photos and videos"); // InvalidMediaMixException("Cannot mix photos
																		// and videos");
		}

		return hasVideo ? MediaType.VIDEO : MediaType.PHOTO;
	}

	private void validateRules(MediaType mediaType, List<MultipartFile> files, Long logId) {

		int existingCount = logMediaRepository.countByLogId(logId);

		if (mediaType == MediaType.PHOTO) {
			if (existingCount + files.size() > 10) {
				throw new RuntimeException("Max 10 photos allowed"); // new MediaLimitExceededException("Max 10 photos
																		// allowed");
			}
		}

		if (mediaType == MediaType.VIDEO) {
			if (existingCount + files.size() > 3) {
				throw new RuntimeException("Max 3 videos allowed"); // new MediaLimitExceededException("Max 3 videos
																	// allowed");
			}

			for (MultipartFile file : files) {
				//int duration = extractVideoDuration(file); // ffmpeg / metadata
				//Implement it later
				int duration = 30;
				if (duration > 120) {
					throw new RuntimeException("video duration exceeded"); // new
																			// VideoDurationExceededException(duration);
				}
			}
		}
	}

	private void saveMedia(Log log, MultipartFile file, MediaType mediaType) throws Exception {

		//String extension = getExtension(file);
		 // Build new filename
        String extension = Objects.requireNonNull(file.getOriginalFilename())
                .substring(file.getOriginalFilename().lastIndexOf("."));
        
		String fileName = UUID.randomUUID() + extension;

		Path uploadPath = Paths.get(uploadDir);
		//Files.copy(file.getInputStream(), path);
		
		if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
		
		Path newFilePath = uploadPath.resolve(fileName);
		
		 // Save new file
        Files.copy(file.getInputStream(), newFilePath, StandardCopyOption.REPLACE_EXISTING);

        System.out.println("Saving new image to: " + newFilePath.toAbsolutePath());

        // Build public URL
        String newFileUrl = publicUrl + "/" + fileName;

		LogMedia media = new LogMedia();
		media.setLog(log);
		media.setMediaType(mediaType);
		media.setMediaUrl(newFileUrl);

//		if (mediaType == MediaType.VIDEO) {
//			media.setDurationSec(extractVideoDuration(file));
//		}
		
		System.out.println("Before save: " + file.getOriginalFilename());

		LogMedia saved = logMediaRepository.save(media);

		System.out.println("Saved id = " + saved.getId());
		//logMediaRepository.save(media);
	}


}
