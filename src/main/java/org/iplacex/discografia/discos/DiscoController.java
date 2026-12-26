package org.iplacex.discografia.discos;

import java.util.List;
import java.util.Optional;

import org.iplacex.discografia.artistas.IArtistaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class DiscoController {

    @Autowired
    private IDiscoRepository discoRepo;

    @Autowired
    private IArtistaRepository artistaRepo;

    @PostMapping(
        value = "/disco",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Object> HandlePostDiscoRequest(@RequestBody Disco disco) {
        if (disco.idArtista == null || !artistaRepo.existsById(disco.idArtista)) {
            return new ResponseEntity<>(
                "No se puede insertar el disco: el artista no existe con id: " + disco.idArtista,
                (HttpHeaders) null,
                HttpStatus.NOT_FOUND
            );
        }
        try {
            disco._id = null;
            Disco guardado = discoRepo.save(disco);
            return new ResponseEntity<>(guardado, (HttpHeaders) null, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(
                "Error al insertar disco: " + e.getMessage(),
                (HttpHeaders) null,
                HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @GetMapping(
        value = "/discos",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<Disco>> HandleGetDiscosRequest() {
        List<Disco> discos = discoRepo.findAll();
        return new ResponseEntity<>(discos, (HttpHeaders) null, HttpStatus.OK);
    }

    @GetMapping(
        value = "/disco/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Object> HandleGetDiscoRequest(@PathVariable("id") String id) {
        Optional<Disco> disco = discoRepo.findById(id);
        if (disco.isEmpty()) {
            return new ResponseEntity<>("Disco no encontrado con id: " + id, (HttpHeaders) null, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(disco.get(), (HttpHeaders) null, HttpStatus.OK);
    }

    @GetMapping(
        value = "/artista/{id}/discos",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<Disco>> HandleGetDiscosByArtistaRequest(@PathVariable("id") String id) {
        List<Disco> discos = discoRepo.findDiscosByIdArtista(id);
        return new ResponseEntity<>(discos, (HttpHeaders) null, HttpStatus.OK);
    }
}