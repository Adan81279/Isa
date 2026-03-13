package mx.utvt.evaluaciondocente.mapper;

import mx.utvt.evaluaciondocente.config.MapStructConfig;
import mx.utvt.evaluaciondocente.dto.DocenteRequestDTO;
import mx.utvt.evaluaciondocente.dto.DocenteResponseDTO;
import mx.utvt.evaluaciondocente.entity.Docente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        config = MapStructConfig.class,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface DocenteMapper {

    // RequestDTO → Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "evaluaciones", ignore = true)
    Docente toEntity(DocenteRequestDTO dto);

    // Entity → ResponseDTO
    DocenteResponseDTO toResponseDTO(Docente entity);

    // Lista de entidades → lista de ResponseDTOs
    List<DocenteResponseDTO> toResponseDTOList(List<Docente> entities);

    // Actualizar entidad existente desde DTO (para PUT)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "evaluaciones", ignore = true)
    void updateEntityFromDTO(DocenteRequestDTO dto, @MappingTarget Docente entity);
}