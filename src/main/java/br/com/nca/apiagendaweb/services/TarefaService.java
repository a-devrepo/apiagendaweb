package br.com.nca.apiagendaweb.services;


import br.com.nca.apiagendaweb.dtos.CategoriaResponse;
import br.com.nca.apiagendaweb.dtos.TarefaRequest;
import br.com.nca.apiagendaweb.dtos.TarefaResponse;
import br.com.nca.apiagendaweb.entities.Tarefa;
import br.com.nca.apiagendaweb.enums.Prioridade;
import br.com.nca.apiagendaweb.repositories.CategoriaRepository;
import br.com.nca.apiagendaweb.repositories.TarefaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class TarefaService {

    private TarefaRepository tarefaRepository;
    private CategoriaRepository categoriaRepository;

    public TarefaService(TarefaRepository tarefaRepository, CategoriaRepository categoriaRepository) {
        this.tarefaRepository = tarefaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public TarefaResponse cadastrar(TarefaRequest request) {

        var categoria = categoriaRepository.findById(request.getCategoriaId());

        if (categoria.isEmpty()) {
            throw new IllegalArgumentException("A categoria informada não existe, verifique o ID");
        }

        var tarefa = toTarefa(request);

        tarefa.setCategoria(categoria.get());

        tarefaRepository.save(tarefa);

        return toResponse(tarefa);
    }


    public List<TarefaResponse> consultar() {

        var tarefas = tarefaRepository.findAll();

        return tarefas.stream().map(tarefa -> toResponse(tarefa)).toList();
    }

    public TarefaResponse excluir(UUID id) {

        var tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada para exclusão."));

        tarefaRepository.delete(tarefa);

        return toResponse(tarefa);
    }

    public List<TarefaResponse> buscarPorPeriodo(LocalDate dataMin, LocalDate dataMax) {

        List<Tarefa> tarefas = tarefaRepository.buscarPorData(dataMin, dataMax);

        return tarefas.stream()
                .map(this::toResponse)
                .toList();
    }

    public TarefaResponse consultarPorID(UUID id) {

        var tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada."));

        return toResponse(tarefa);
    }

    public TarefaResponse atualizar(UUID id, TarefaRequest request) {

        var tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada para atualizar."));

        var categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new IllegalArgumentException("A categoria informada não existe, verifique o ID"));

        tarefa.setCategoria(categoria);

        copyFrom(request, tarefa);

        tarefaRepository.save(tarefa);

        return toResponse(tarefa);
    }

    public TarefaResponse obterPorId(UUID id) {
        var tarefaExistente = tarefaRepository.findById(id);
        if (tarefaExistente.isEmpty()) {
            throw new IllegalArgumentException
                    ("A tarefa não foi encontrada. Verifique o ID informado.");
        }
        var tarefa = tarefaExistente.get();
        return toResponse(tarefa);
    }

    private Tarefa toTarefa(TarefaRequest request) {

        var tarefa = new Tarefa();

        tarefa.setNome(request.getNome());

        var dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        tarefa.setData(LocalDate.parse(request.getData(), dateFormatter));

        var horaForatter = DateTimeFormatter.ofPattern("HH:mm");
        tarefa.setHora(LocalTime.parse(request.getHora(), horaForatter));

        tarefa.setPrioridade(Prioridade.valueOf(request.getPrioridade()));

        tarefa.setUsuarioId(UUID.randomUUID());

        return tarefa;
    }

    private void copyFrom(TarefaRequest request, Tarefa tarefa) {
        tarefa.setNome(request.getNome());
        tarefa.setData(LocalDate.parse(request.getData(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        tarefa.setHora(LocalTime.parse(request.getHora(), DateTimeFormatter.ofPattern("HH:mm")));
        tarefa.setPrioridade(Prioridade.valueOf(request.getPrioridade()));
    }

    private TarefaResponse toResponse(Tarefa tarefa) {

        var response = new TarefaResponse();

        response.setId(tarefa.getId());
        response.setNome(tarefa.getNome());
        response.setData(tarefa.getData().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        response.setHora(tarefa.getHora().format(DateTimeFormatter.ofPattern("HH:mm")));
        response.setPrioridade(tarefa.getPrioridade().toString());

        if (tarefa.getCategoria() != null) {
            response.setCategoria(new CategoriaResponse());
            response.getCategoria().setId(tarefa.getCategoria().getId());
            response.getCategoria().setNome(tarefa.getCategoria().getNome());
        }

        return response;
    }
}
