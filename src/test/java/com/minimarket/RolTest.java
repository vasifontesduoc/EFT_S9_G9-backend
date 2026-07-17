package com.minimarket;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RolTest {

    @Test
    void testCrearRol() {

        Rol rol = new Rol();
        rol.setNombre("ADMIN");

        assertNotNull(rol);
        assertEquals("ADMIN", rol.getNombre());
    }

    @Test
    void testCrearRolConUsuarios() {

        Usuario usuario = new Usuario();
        usuario.setUsername("admin");

        Set<Usuario> usuarios = new HashSet<>();
        usuarios.add(usuario);

        Rol rol = new Rol();
        rol.setId(1L);
        rol.setNombre("ADMIN");
        rol.setUsuarios(usuarios);

        assertEquals(1L, rol.getId());
        assertEquals("ADMIN", rol.getNombre());
        assertEquals(1, rol.getUsuarios().size());
    }

    @Test
    void testGettersYSetters() {

        Rol rol = new Rol();

        rol.setId(10L);
        rol.setNombre("USER");

        Set<Usuario> usuarios = new HashSet<>();

        Usuario usuario = new Usuario();
        usuario.setUsername("cliente");

        usuarios.add(usuario);

        rol.setUsuarios(usuarios);

        assertEquals(10L, rol.getId());
        assertEquals("USER", rol.getNombre());
        assertNotNull(rol.getUsuarios());
        assertEquals(1, rol.getUsuarios().size());
    }
}