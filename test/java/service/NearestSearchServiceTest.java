package service;

import domain.Station;
import domain.Stations;
import dto.StationDistDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repos.WMSRepository;
import trees.KDTree;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NearestSearchServiceTest {

    private NearestSearchService service;

    @BeforeEach
    void setUp() {
        // Não usamos WMSRepository.enableTestMode() aqui para garantir que
        // o getInstance() devolve a mesma instância no teste e dentro do serviço.
        // Em vez disso, obtemos a instância e injetamos manualmente as nossas estações de teste.

        WMSRepository.disableTestMode();
        WMSRepository repo = WMSRepository.getInstance();

        // 1. Criar estações de teste
        Stations stations = new Stations();

        // Limpar dados anteriores se existirem (para garantir isolamento)
        stations.clear();

        // Station A: Paris (44.0, 6.0)
        stations.loadStation(new String[]{"FR", "Europe/Paris", "CET", "A-Station", "44.0", "6.0", "true", "false", "false"});
        // Station B: Paris, um pouco mais longe (44.1, 6.0)
        stations.loadStation(new String[]{"FR", "Europe/Paris", "CET", "B-Station", "44.1", "6.0", "false", "false", "false"});
        // Station C: Berlin, muito longe (52.5, 13.4)
        stations.loadStation(new String[]{"DE", "Europe/Berlin", "CET", "C-Station", "52.5", "13.4", "true", "false", "false"});

        // 2. Construir a árvore
        stations.bulkBuildKDTree();

        // 3. Injetar no repositório (substitui o que lá estava)
        repo.setStations(stations);

        // 4. Criar o serviço (usa o construtor vazio que vai ao repo)
        service = new NearestSearchService();
    }

    @Test
    void testFindNearestN_NoFilter() {
        // Ponto perto de A (44.01, 6.0)
        double lat = 44.01;
        double lon = 6.0;

        List<StationDistDTO> result = service.findNearestN(lat, lon, 3, null);

        assertEquals(3, result.size());
        // Ordem esperada: A (mais perto) -> B -> C (longe)
        assertEquals("A-Station", result.get(0).getName());
        assertEquals("B-Station", result.get(1).getName());
        assertEquals("C-Station", result.get(2).getName());
    }

    @Test
    void testFindNearestN_WithFilter_Paris() {
        double lat = 44.01;
        double lon = 6.0;

        // Filtrar por "Europe/Paris"
        List<StationDistDTO> result = service.findNearestN(lat, lon, 5, "Europe/Paris");

        // Apenas A e B
        assertEquals(2, result.size());
        assertEquals("A-Station", result.get(0).getName());
        assertEquals("B-Station", result.get(1).getName());
        assertTrue(result.stream().allMatch(s -> s.getCountry().equals("FR")));
    }

    @Test
    void testFindNearestN_WithFilter_Berlin() {
        double lat = 44.01;
        double lon = 6.0;

        // Filtrar por "Europe/Berlin"
        List<StationDistDTO> result = service.findNearestN(lat, lon, 5, "Europe/Berlin");

        // Apenas C
        assertEquals(1, result.size());
        assertEquals("C-Station", result.get(0).getName());
        assertEquals("DE", result.get(0).getCountry());
    }

    @Test
    void testFindNearestN_InvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> service.findNearestN(0, 0, 0, null));
        assertThrows(IllegalArgumentException.class, () -> service.findNearestN(0, 0, -1, null));
    }
}