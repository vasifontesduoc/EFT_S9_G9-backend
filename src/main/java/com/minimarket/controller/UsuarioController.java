package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Tag(name = "Usuarios", description = "Endpoints para la gestión de usuarios del sistema.")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

        @Autowired
        private UsuarioService usuarioService;

        @Operation(operationId = "listarUsuarios", summary = "Listar usuarios", description = "Obtiene todos los usuarios registrados.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Usuario.class))),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping
        public CollectionModel<EntityModel<Usuario>> listarUsuarios() {

                List<EntityModel<Usuario>> usuarios = usuarioService.findAll().stream()
                                .map(usuario -> EntityModel.of(usuario,
                                                linkTo(methodOn(UsuarioController.class)
                                                                .obtenerUsuarioPorId(usuario.getId())).withSelfRel()))
                                .collect(Collectors.toList());

                return CollectionModel.of(
                                usuarios,
                                linkTo(methodOn(UsuarioController.class)
                                                .listarUsuarios()).withSelfRel());
        }

        @Operation(operationId = "obtenerUsuarioPorId", summary = "Buscar usuario por ID", description = "Obtiene un usuario según su identificador.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Usuario encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Usuario.class))),
                        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<Usuario>> obtenerUsuarioPorId(

                        @Parameter(description = "ID del usuario", example = "1") @PathVariable Long id) {

                Optional<Usuario> usuario = usuarioService.findById(id);

                if (usuario.isEmpty()) {
                        return ResponseEntity.notFound().build();
                }

                EntityModel<Usuario> recurso = EntityModel.of(usuario.get());

                recurso.add(
                                linkTo(methodOn(UsuarioController.class)
                                                .obtenerUsuarioPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(UsuarioController.class)
                                                .listarUsuarios())
                                                .withRel("usuarios"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "crearUsuario", summary = "Crear usuario", description = "Registra un nuevo usuario.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Usuario creado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Usuario.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PostMapping
        public ResponseEntity<EntityModel<Usuario>> guardarUsuario(

                        @Valid @RequestBody Usuario usuario) {

                Usuario nuevo = usuarioService.save(usuario);

                EntityModel<Usuario> recurso = EntityModel.of(nuevo);

                recurso.add(
                                linkTo(methodOn(UsuarioController.class)
                                                .obtenerUsuarioPorId(nuevo.getId()))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(UsuarioController.class)
                                                .listarUsuarios())
                                                .withRel("usuarios"));

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(recurso);
        }

        @Operation(operationId = "actualizarUsuario", summary = "Actualizar usuario", description = "Actualiza un usuario existente.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Usuario.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PutMapping("/{id}")
        public ResponseEntity<EntityModel<Usuario>> actualizarUsuario(

                        @Parameter(description = "ID del usuario", example = "1") @PathVariable Long id,

                        @Valid @RequestBody Usuario usuario) {

                Optional<Usuario> existente = usuarioService.findById(id);

                if (existente.isEmpty()) {
                        return ResponseEntity.notFound().build();
                }

                usuario.setId(id);

                Usuario actualizado = usuarioService.save(usuario);

                EntityModel<Usuario> recurso = EntityModel.of(actualizado);

                recurso.add(
                                linkTo(methodOn(UsuarioController.class)
                                                .obtenerUsuarioPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(UsuarioController.class)
                                                .listarUsuarios())
                                                .withRel("usuarios"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "eliminarUsuario", summary = "Eliminar usuario", description = "Elimina un usuario del sistema.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarUsuario(

                        @Parameter(description = "ID del usuario", example = "1") @PathVariable Long id) {

                Optional<Usuario> usuario = usuarioService.findById(id);

                if (usuario.isEmpty()) {
                        return ResponseEntity.notFound().build();
                }

                usuarioService.deleteById(id);

                return ResponseEntity.noContent().build();
        }
}