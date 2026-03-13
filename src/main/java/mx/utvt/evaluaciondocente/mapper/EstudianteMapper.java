package mx.utvt.evaluaciondocente.mapper;

import mx.utvt.evaluaciondocente.config.MapStructConfig;
import mx.utvt.evaluaciondocente.dto.EstudianteRequestDTO;
import mx.utvt.evaluaciondocente.dto.EstudianteResponseDTO;
import mx.utvt.evaluaciondocente.entity.Estudiante;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        config = MapStructConfig.class,
        // Si un campo del source es null, ignora y conserva el valor actual del target
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface EstudianteMapper {

    // RequestDTO → Entity (para crear)
    // Ignoramos 'id' y 'evaluaciones' porque los maneja JPA automáticamente
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "evaluaciones", ignore = true)
    Estudiante toEntity(EstudianteRequestDTO dto);

    // Entity → ResponseDTO (para responder al cliente)
    EstudianteResponseDTO toResponseDTO(Estudiante entity);

    // Lista de entidades → lista de ResponseDTOs
    List<EstudianteResponseDTO> toResponseDTOList(List<Estudiante> entities);

    // Actualizar una entidad existente con datos del DTO (para PUT)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "evaluaciones", ignore = true)
    void updateEntityFromDTO(EstudianteRequestDTO dto, @MappingTarget Estudiante entity);
}