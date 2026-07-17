package com.minimarket.controller;

import com.minimarket.entity.Producto;
import com.minimarket.service.ProductoService;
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

@Tag(name = "Productos", description = "Endpoints para la gestión de productos del sistema.")
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

        @Autowired
        private ProductoService productoService;

        @Operation(operationId = "listarProductos", summary = "Listar productos", description = "Obtiene todos los productos registrados.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Producto.class))),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping
        public CollectionModel<EntityModel<Producto>> listarProductos() {

                List<EntityModel<Producto>> productos = productoService.findAll()
                                .stream()
                                .map(producto -> EntityModel.of(producto,
                                                linkTo(methodOn(ProductoController.class)
                                                                .obtenerProductoPorId(producto.getId())).withSelfRel()))
                                .collect(Collectors.toList());

                return CollectionModel.of(
                                productos,
                                linkTo(methodOn(ProductoController.class)
                                                .listarProductos()).withSelfRel());
        }

        @Operation(operationId = "obtenerProductoPorId", summary = "Buscar producto por ID", description = "Obtiene un producto según su identificador.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Producto encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Producto.class))),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
                        @Parameter(description = "ID del producto", example = "1") @PathVariable Long id) {

                Producto producto = productoService.findById(id);

                EntityModel<Producto> recurso = EntityModel.of(producto);

                recurso.add(
                                linkTo(methodOn(ProductoController.class)
                                                .obtenerProductoPorId(id)).withSelfRel());

                recurso.add(
                                linkTo(methodOn(ProductoController.class)
                                                .listarProductos()).withRel("productos"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "crearProducto", summary = "Crear producto", description = "Registra un nuevo producto.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Producto creado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Producto.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PostMapping
        public ResponseEntity<EntityModel<Producto>> guardarProducto(
                        @Valid @RequestBody Producto producto) {

                Producto nuevo = productoService.save(producto);

                EntityModel<Producto> recurso = EntityModel.of(nuevo);

                recurso.add(
                                linkTo(methodOn(ProductoController.class)
                                                .obtenerProductoPorId(nuevo.getId()))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(ProductoController.class)
                                                .listarProductos())
                                                .withRel("productos"));

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(recurso);
        }

        @Operation(operationId = "actualizarProducto", summary = "Actualizar producto", description = "Actualiza un producto existente.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Producto.class))),
                        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @PutMapping("/{id}")
        public ResponseEntity<EntityModel<Producto>> actualizarProducto(
                        @Parameter(description = "ID del producto", example = "1") @PathVariable Long id,

                        @Valid @RequestBody Producto producto) {

                productoService.findById(id);

                producto.setId(id);

                Producto actualizado = productoService.save(producto);

                EntityModel<Producto> recurso = EntityModel.of(actualizado);

                recurso.add(
                                linkTo(methodOn(ProductoController.class)
                                                .obtenerProductoPorId(id))
                                                .withSelfRel());

                recurso.add(
                                linkTo(methodOn(ProductoController.class)
                                                .listarProductos())
                                                .withRel("productos"));

                return ResponseEntity.ok(recurso);
        }

        @Operation(operationId = "eliminarProducto", summary = "Eliminar producto", description = "Elimina un producto del sistema.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarProducto(
                        @Parameter(description = "ID del producto", example = "1") @PathVariable Long id) {

                productoService.findById(id);

                productoService.deleteById(id);

                return ResponseEntity.noContent().build();
        }
}