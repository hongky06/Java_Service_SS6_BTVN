package spring_boot.session06miniproject.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponseDTO {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private String imageUrl;
}
