package br.com.nca.apiagendaweb.controllers;

import br.com.nca.apiagendaweb.dtos.TarefaRequest;
import br.com.nca.apiagendaweb.services.TarefaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tarefas")
public class TarefasController {

    private TarefaService tarefaService;

    public TarefasController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @PostMapping
    public ResponseEntity<?> post(@Valid @RequestBody TarefaRequest request){
        var response = tarefaService.cadastrar(request);
        return ResponseEntity.ok().body(response);
    }

    @PutMapping
    public ResponseEntity<?> put(@PathVariable UUID id, @Valid @RequestBody TarefaRequest request){
        var response = tarefaService.atualizar(id, request);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping
    public ResponseEntity<?> get(){
        var response = tarefaService.consultar();
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable UUID id){
        var response = tarefaService.consultarPorID(id);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/{dataMin}/{dataMax}")
    public ResponseEntity<?> get(@PathVariable("dataMin") LocalDate dataMin,@PathVariable("dataMax") LocalDate dataMax){
        var response = tarefaService.buscarPorPeriodo(dataMin,dataMax);
        return ResponseEntity.ok().body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id){
        var response = tarefaService.excluir(id);
        return ResponseEntity.ok().body(response);
    }
}
