package spring_boot.session06miniproject.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import spring_boot.session06miniproject.dto.CourseRequestDTO;
import spring_boot.session06miniproject.dto.CourseResponseDTO;
import spring_boot.session06miniproject.entity.Course;
import spring_boot.session06miniproject.repository.CourseRepository;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final FileStorageService fileStorageService;

    private CourseResponseDTO mapToResponse(Course course) {

        return CourseResponseDTO.builder()
                .id(course.getId())
                .name(course.getName())
                .description(course.getDescription())
                .price(course.getPrice())
                .imageUrl(course.getImageUrl())
                .build();
    }

    public Page<CourseResponseDTO> getAllCourses(
            int page,
            int size,
            String sort
    ) {

        String[] sortParts = sort.split(",");

        Sort.Direction direction =
                Sort.Direction.fromString(sortParts[1]);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortParts[0])
        );

        return courseRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    public CourseResponseDTO getCourseById(Long id) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found with id = " + id
                        ));

        return mapToResponse(course);
    }

    public CourseResponseDTO createCourse(CourseRequestDTO dto) {

        Course course = Course.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .build();

        return mapToResponse(courseRepository.save(course));
    }

    public CourseResponseDTO updateCourse(
            Long id,
            CourseRequestDTO dto
    ) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found with id = " + id
                        ));

        course.setName(dto.getName());
        course.setDescription(dto.getDescription());
        course.setPrice(dto.getPrice());

        return mapToResponse(courseRepository.save(course));
    }

    public CourseResponseDTO patchCourse(
            Long id,
            Map<String, Object> updates
    ) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found with id = " + id
                        ));

        if (updates.containsKey("name")) {
            course.setName((String) updates.get("name"));
        }

        if (updates.containsKey("description")) {
            course.setDescription((String) updates.get("description"));
        }

        if (updates.containsKey("price")) {
            course.setPrice(
                    Double.valueOf(updates.get("price").toString())
            );
        }

        return mapToResponse(courseRepository.save(course));
    }

    public void deleteCourse(Long id) throws IOException {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found with id = " + id
                        ));

        fileStorageService.deleteFile(course.getImageUrl());

        courseRepository.delete(course);
    }

    public CourseResponseDTO uploadImage(
            Long id,
            MultipartFile file
    ) throws IOException {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found with id = " + id
                        ));

        if (course.getImageUrl() != null) {
            fileStorageService.deleteFile(course.getImageUrl());
        }

        String imageUrl = fileStorageService.saveFile(file);

        course.setImageUrl(imageUrl);

        return mapToResponse(courseRepository.save(course));
    }

    public void deleteImage(Long id) throws IOException {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found with id = " + id
                        ));

        if (course.getImageUrl() == null) {
            throw new RuntimeException(
                    "Course does not have image"
            );
        }

        fileStorageService.deleteFile(course.getImageUrl());

        course.setImageUrl(null);

        courseRepository.save(course);
    }
}
