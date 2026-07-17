package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;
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
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Tag(name = "Carrito", description = "Endpoints para la gestión del carrito de compras.")
@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

        @Autowired
        private CarritoService carritoService;

        @Operation(operationId = "listarCarrito", summary = "Listar carrito", description = "Obtiene todos los registros del carrito de compras.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Carrito.class))),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping
        public CollectionModel<EntityModel<Carrito>> listarCarrito() {

                List<EntityModel<Carrito>> carrito = carritoService.findAll()
                                .stream()
                                .map(item -> EntityModel.of(item,
                                                linkTo(methodOn(CarritoController.class)
                                                                .obtenerCarritoPorId(item.getId())).withSelfRel()))
                                .collect(Collectors.toList());

                return CollectionModel.of(
                                carrito,
                                linkTo(methodOn(CarritoController.class)
                                                .listarCarrito()).withSelfRel());
        }

        @Operation(operationId = "obtenerCarritoPorId", summary = "Obtener carrito por ID", description = "Obtiene un registro del carrito según su identificador.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Registro encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Carrito.class))),
                        @ApiResponse(responseCode = "404", description = "Registro no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<Carrito>> obtenerCarritoPorId(

                        @Parameter(description = "ID del registro del carrito", example = "1") @PathVariable Long id) {

                Carrito carrito = carritoService.findById(id);

                EntityModel<Carrito> recurso = EntityModel.of(carrito);

                recurso.add(
                                linkTo(methodOn(CarritoController.class)
                                                .obtenerCarritoPorId(id)).withSelfRel());

                recurso.add(
                                linkTo(methodOn(CarritoController.class)
                                                .listarCarrito()).withRel("carrito"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "agregarProductoCarrito", summary = "Agregar producto al carrito", description = "Agrega un nuevo producto al carrito de compras.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Producto agregado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Carrito.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PostMapping
        public ResponseEntity<EntityModel<Carrito>> agregarProductoAlCarrito(

                        @Valid @RequestBody Carrito carrito) {

                Carrito nuevo = carritoService.save(carrito);

                EntityModel<Carrito> recurso = EntityModel.of(nuevo);

                recurso.add(
                                linkTo(methodOn(CarritoController.class)
                                                .obtenerCarritoPorId(nuevo.getId()))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(CarritoController.class)
                                                .listarCarrito())
                                                .withRel("carrito"));

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(recurso);
        }

        @Operation(operationId = "actualizarCarrito", summary = "Actualizar carrito", description = "Actualiza un registro existente del carrito.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Registro actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Carrito.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "404", description = "Registro no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PutMapping("/{id}")
        public ResponseEntity<EntityModel<Carrito>> actualizarCarrito(

                        @Parameter(description = "ID del registro del carrito", example = "1") @PathVariable Long id,

                        @Valid @RequestBody Carrito carrito) {

                carritoService.findById(id);

                carrito.setId(id);

                Carrito actualizado = carritoService.save(carrito);

                EntityModel<Carrito> recurso = EntityModel.of(actualizado);

                recurso.add(
                                linkTo(methodOn(CarritoController.class)
                                                .obtenerCarritoPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(CarritoController.class)
                                                .listarCarrito())
                                                .withRel("carrito"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "eliminarProductoCarrito", summary = "Eliminar producto del carrito", description = "Elimina un registro del carrito de compras.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Registro eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Registro no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarProductoDelCarrito(

                        @Parameter(description = "ID del registro del carrito", example = "1") @PathVariable Long id) {

                carritoService.findById(id);

                carritoService.deleteById(id);

                return ResponseEntity.noContent().build();
        }
}