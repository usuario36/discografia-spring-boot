package org.iplacex.discografia.artistas;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class ArtistaController {

    @Autowired
    private IArtistaRepository artistaRepo;

    @PostMapping(
        value = "/artista",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Object> HandleInsertArtistaRequest(@RequestBody Artista artista) {
        try {
            artista._id = null;
            Artista guardado = artistaRepo.save(artista);
            return new ResponseEntity<>(guardado, (HttpHeaders) null, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(
                "Error al insertar artista: " + e.getMessage(),
                (HttpHeaders) null,
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @GetMapping(
        value = "/artistas",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<Artista>> HandleGetAristasRequest() {
        List<Artista> artistas = artistaRepo.findAll();
        return new ResponseEntity<>(artistas, (HttpHeaders) null, HttpStatus.OK);
    }

    @GetMapping(
        value = "/artista/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Object> HandleGetArtistaRequest(@PathVariable("id") String id) {
        Optional<Artista> artista = artistaRepo.findById(id);
        if (artista.isEmpty()) {
            return new ResponseEntity<>("Artista no encontrado con id: " + id, (HttpHeaders) null, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(artista.get(), (HttpHeaders) null, HttpStatus.OK);
    }

    @PutMapping(
        value = "/artista/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Object> HandleUpdateArtistaRequest(
        @PathVariable("id") String id,
        @RequestBody Artista artista
    ) {
        if (!artistaRepo.existsById(id)) {
            return new ResponseEntity<>(
                "No se puede actualizar: artista no encontrado con id: " + id,
                (HttpHeaders) null,
                HttpStatus.NOT_FOUND
            );
        }
        try {
            artista._id = id;
            Artista actualizado = artistaRepo.save(artista);
            return new ResponseEntity<>(actualizado, (HttpHeaders) null, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(
                "Error al actualizar artista: " + e.getMessage(),
                (HttpHeaders) null,
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @DeleteMapping(
        value = "/artista/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Object> HandleDeleteArtistaRequest(@PathVariable("id") String id) {
        if (!artistaRepo.existsById(id)) {
            return new ResponseEntity<>(
                "No se puede eliminar: artista no encontrado con id: " + id,
                (HttpHeaders) null,
                HttpStatus.NOT_FOUND
            );
        }
        try {
            artistaRepo.deleteById(id);
            return new ResponseEntity<>(
                "Artista eliminado correctamente con id: " + id,
                (HttpHeaders) null,
                HttpStatus.OK
            );
        } catch (Exception e) {
            return new ResponseEntity<>(
                "Error al eliminar artista: " + e.getMessage(),
                (HttpHeaders) null,
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }
}