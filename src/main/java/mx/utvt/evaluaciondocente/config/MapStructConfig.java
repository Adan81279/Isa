package mx.utvt.evaluaciondocente.config;

import org.mapstruct.MapperConfig;
import org.mapstruct.ReportingPolicy;

// Configuración global compartida por todos los mappers
@MapperConfig(
        // Spring inyectará los mappers como beans (@Autowired)
        componentModel = "spring",

        // Si hay campos sin mapear, lanza WARNING en compilación (no error)
        unmappedTargetPolicy = ReportingPolicy.WARN,

        // Si hay campos fuente sin mapear, los ignora silenciosamente
        unmappedSourcePolicy = ReportingPolicy.IGNORE
)
public interface MapStructConfig {}