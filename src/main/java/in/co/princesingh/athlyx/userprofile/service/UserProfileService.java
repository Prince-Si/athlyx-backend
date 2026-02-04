package in.co.princesingh.athlyx.userprofile.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import in.co.princesingh.athlyx.common.exception.EmptyFileException;
import in.co.princesingh.athlyx.common.exception.InvalidFileTypeException;
import in.co.princesingh.athlyx.userprofile.dto.UpdateProfileRequest;
import in.co.princesingh.athlyx.userprofile.dto.UserProfileResponse;
import in.co.princesingh.athlyx.userprofile.entity.UserProfile;
import in.co.princesingh.athlyx.userprofile.exception.UserProfileNotFoundException;
import in.co.princesingh.athlyx.userprofile.repository.UserProfileRepository;
import jakarta.transaction.Transactional;

@Service
public class UserProfileService {
	
	private UserProfileRepository userProfileRepository;
	
	@Value("${file.upload-dir}")
	private String uploadDir;

	@Value("${file.public-url}")
	private String publicUrl;


	public UserProfileService(UserProfileRepository userProfileRepository) {
		super();
		this.userProfileRepository = userProfileRepository;
	}
	
	@Transactional
	public void updateProfile(String username, UpdateProfileRequest dto) {

	    UserProfile profile = userProfileRepository
	            .findByUser_Username(username)
	            .orElseThrow(() -> new UserProfileNotFoundException(username));

	    if (dto.displayName() != null) {
	        profile.setDisplayName(dto.displayName());
	    }

	    if (dto.bio() != null) {
	        profile.setBio(dto.bio());
	    }

	    if (dto.height() != null) {
	        profile.setHeight(dto.height());
	    }

	    if (dto.weight() != null) {
	        profile.setWeight(dto.weight());
	    }

	    if (dto.experienceLevel() != null) {
	        profile.setExperienceLevel(dto.experienceLevel());
	    }

	    if (dto.gymName() != null) {
	        profile.setGymName(dto.gymName());
	    }

	    if (dto.location() != null) {
	        profile.setLocation(dto.location());
	    }

	    // No save() needed if entity is managed
	}
	
	
	@Transactional
	public UserProfileResponse getProfileDetails(String username) {
		UserProfile userProfile = userProfileRepository
	            .findByUser_Username(username)
	            .orElseThrow(() -> new UserProfileNotFoundException(username));
		
		UserProfileResponse record = new UserProfileResponse(userProfile.getDisplayName(),userProfile.getBio(),
				userProfile.getHeight(), userProfile.getWeight(),userProfile.getExperienceLevel(),
						userProfile.getGymName(),userProfile.getLocation(),userProfile.getProfileImageUrl());
		
		return record;
	}
	
	
	@Transactional
	public String uploadProfilePhoto(String username, MultipartFile file) {

	    if (file.isEmpty()) {
	        throw new EmptyFileException();
	    }

	    if (!file.getContentType().startsWith("image/")) {
	        throw new InvalidFileTypeException(file.getContentType());
	    }

	    UserProfile profile = userProfileRepository
	            .findByUser_Username(username)
	            .orElseThrow(() -> new UserProfileNotFoundException(username));

	    // 1️⃣ Remember old image
	    String oldImageUrl = profile.getProfileImageUrl();

	    try {
	        // 2️⃣ Build new filename
	        String extension = Objects.requireNonNull(file.getOriginalFilename())
	                .substring(file.getOriginalFilename().lastIndexOf("."));

	        String newFileName = UUID.randomUUID() + extension;

	        Path uploadPath = Paths.get(uploadDir);

	        if (!Files.exists(uploadPath)) {
	            Files.createDirectories(uploadPath);
	        }

	        Path newFilePath = uploadPath.resolve(newFileName);

	        // 3️⃣ Save new file
	        Files.copy(file.getInputStream(), newFilePath, StandardCopyOption.REPLACE_EXISTING);

	        System.out.println("Saving new image to: " + newFilePath.toAbsolutePath());

	        // 4️⃣ Build public URL
	        String newImageUrl = publicUrl + "/" + newFileName;

	        // 5️⃣ Update DB first (important!)
	        profile.setProfileImageUrl(newImageUrl);

	        // 6️⃣ Delete old file safely
	        deleteOldProfilePhoto(oldImageUrl);

	        return newImageUrl;

	    } catch (IOException e) {
	        throw new RuntimeException("Failed to upload file", e);
	    }
	}

	
	private void deleteOldProfilePhoto(String oldImageUrl) {
	    if (oldImageUrl == null || oldImageUrl.isBlank()) {
	        return; // nothing to delete
	    }

	    try {
	        // Extract filename from URL
	        String oldFileName = oldImageUrl.substring(oldImageUrl.lastIndexOf("/") + 1);

	        Path oldFilePath = Paths.get(uploadDir).resolve(oldFileName);

	        if (Files.exists(oldFilePath)) {
	            Files.delete(oldFilePath);
	            System.out.println("Deleted old profile image: " + oldFilePath.toAbsolutePath());
	        }

	    } catch (Exception e) {
	        // DO NOT fail upload if delete fails
	        System.err.println("Failed to delete old profile image: " + e.getMessage());
	    }
	}



	
}
