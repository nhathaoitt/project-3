package com.devon.building.service;

import com.devon.building.config.TestContainerConfiguration;
import com.devon.building.convertor.BuildingConvertor;
import com.devon.building.entity.Building;
import com.devon.building.model.dto.AssignmentBuildingDTO;
import com.devon.building.model.dto.BuildingDTO;
import com.devon.building.model.dto.BuildingResponseDTO;
import com.devon.building.repository.BuildingRepository;
import com.devon.building.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Slf4j
@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class BuildingServiceTest extends TestContainerConfiguration {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private BuildingConvertor buildingConvertor;

    @Autowired
    private BuildingService buildingService;

    BuildingDTO buildingDTO = new BuildingDTO();

    @BeforeEach
    void set_up() {
        buildingDTO.setName("Hao Building Updated");
        buildingDTO.setStreet("Võ Văn Tần");
        buildingDTO.setWard("Phường 6");
        buildingDTO.setDistrict("QUAN_3");
        buildingDTO.setManagerName("Hao IT Updated");
        buildingDTO.setManagerPhone("0901002000");
        buildingDTO.setFloorArea(600L);
        buildingDTO.setLevel("3");
        buildingDTO.setPrice(30L);
        buildingDTO.setNumberOfBasement(3L);
        buildingDTO.setTypeCode(List.of("TANG_TRET", "NGUYEN_CAN"));
        buildingDTO.setRentArea("150, 258, 358");

    }

    @Test
    void testConnectionContainer() {
        log.info("MySQL container is running: " + mysqlContainer.isRunning());
    }

    @Test
    @DisplayName("Create building successfully")
    void create_Building_Success() {
        //execute
        BuildingResponseDTO result = buildingService.saveBuilding(buildingDTO);

        //assert
        Assertions.assertNotNull(result);
        List<String> typeCodes = Arrays.asList(result.getTypeCode().split(","));
        Assertions.assertEquals(buildingDTO.getName(), result.getName());
        Assertions.assertEquals(buildingDTO.getDistrict(), result.getDistrict());
        Assertions.assertEquals(buildingDTO.getManagerName(), result.getManagerName());
        Assertions.assertEquals(buildingDTO.getManagerPhone(), result.getManagerPhone());
        Assertions.assertEquals(buildingDTO.getFloorArea(), result.getFloorArea());
        Assertions.assertEquals(buildingDTO.getLevel(), result.getLevel());
        Assertions.assertEquals(buildingDTO.getPrice(), result.getPrice());
        Assertions.assertEquals(buildingDTO.getNumberOfBasement(), result.getNumberOfBasement());
        Assertions.assertEquals(buildingDTO.getTypeCode(), typeCodes);
        Assertions.assertEquals(buildingDTO.getRentArea(), result.getRentArea());
    }

    @Test
    @DisplayName("Update building fail when id not found")
    void update_fail_id_not_found() {
        //set up
        Building building = new Building();
        building.setName("Hao Building");
        building.setStreet("Mai Chí Thọ"); // <-- Bổ sung để fix lỗi NOT NULL
        building.setWard("An Phú");
        building.setDistrict("QUAN_2");
        building.setManagerName("Hao IT");
        building.setManagerPhone("0901001000");
        building.setFloorArea(500L);
        building.setLevel("2");
        building.setPrice(25L);
        building.setNumberOfBasement(2L);
        building.setTypeCode("NOI_THAT");
        buildingRepository.saveAndFlush(building);
        buildingDTO.setId(building.getId() + 999);
        Assertions.assertThrows(EntityNotFoundException.class, () -> buildingService.updateBuilding(buildingDTO));
        Assertions.assertFalse(buildingRepository.existsById(building.getId() + 999));

    }

    @Test
    @DisplayName("Update building successfully")
    void update_success() {
        // set up
        Building building = new Building();
        building.setName("Hao Building");
        building.setStreet("Mai Chí Thọ"); // <-- Bổ sung để fix lỗi NOT NULL
        building.setWard("An Phú");
        building.setDistrict("QUAN_2");
        building.setManagerName("Hao IT");
        building.setManagerPhone("0901001000");
        building.setFloorArea(500L);
        building.setLevel("2");
        building.setPrice(25L);
        building.setNumberOfBasement(2L);
        building.setTypeCode("NOI_THAT");
        building.setRentAreas(new ArrayList<>());

        building = buildingRepository.saveAndFlush(building);

        // Chuẩn bị DTO dữ liệu mới để update
        buildingDTO.setId(building.getId());

        // execute
        BuildingResponseDTO result = buildingService.updateBuilding(buildingDTO);

        //assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals(buildingDTO.getName(), result.getName());
        Assertions.assertEquals(buildingDTO.getDistrict(), result.getDistrict());
        Assertions.assertEquals(buildingDTO.getManagerName(), result.getManagerName());
        Assertions.assertEquals(buildingDTO.getManagerPhone(), result.getManagerPhone());
        Assertions.assertEquals(buildingDTO.getFloorArea(), result.getFloorArea());
        Assertions.assertEquals(buildingDTO.getRentArea(), result.getRentArea());
    }

    @Test
    @DisplayName("Delete building fail when id not found")
    void delete_fail_id_not_found() {
        //set up
        List<Long> ids = Collections.emptyList();
        //assert
        Assertions.assertThrows(IllegalArgumentException.class, () -> buildingService.deleteBuilding(ids));
    }

    @Test
    @DisplayName("Delete building successfully")
    void delete_success() {
        // set up
        List<Long> ids = List.of(1L, 2L, 3L);
        //assert
        Assertions.assertDoesNotThrow(() -> buildingService.deleteBuilding(ids));
    }

    @Test
    @DisplayName("Assign building fail when buildingId is null")
    void assign_building_fail_buildingId_null() {
        // set up
        AssignmentBuildingDTO assignmentBuildingDTO = new AssignmentBuildingDTO();
        assignmentBuildingDTO.setBuildingId(999L);
        assignmentBuildingDTO.setStaffIds(List.of(1L, 2L, 3L));
        //assert
        Assertions.assertThrows(EntityNotFoundException.class, () -> buildingService.assignBuilding(assignmentBuildingDTO));
        Assertions.assertFalse(buildingRepository.existsById(999L));
    }

    @Test
    @DisplayName("Assign building fail when staffIds is null")
    void assign_building_fail_staffIds_null() {
        // set up
        Building building = new Building();
        building.setName("Hao Building");
        building.setStreet("Mai Chí Thọ");
        building.setWard("An Phú");
        building.setDistrict("QUAN_2");
        building.setManagerName("Hao IT");
        building.setManagerPhone("0901001000");
        building.setFloorArea(500L);
        building.setLevel("2");
        building.setPrice(25L);
        building.setNumberOfBasement(2L);
        building.setTypeCode("NOI_THAT");
        Building savedBuilding = buildingRepository.saveAndFlush(building);
        AssignmentBuildingDTO assignmentBuildingDTO = new AssignmentBuildingDTO();
        assignmentBuildingDTO.setBuildingId(savedBuilding.getId());
        assignmentBuildingDTO.setStaffIds(null);
        //assert
        Assertions.assertThrows(InvalidDataAccessApiUsageException.class, () -> buildingService.assignBuilding(assignmentBuildingDTO));
    }

    @Test
    @DisplayName("Assign building successfully")
    void assign_building_success() {
        // set up
        Building building = new Building();
        building.setName("Hao Building");
        building.setStreet("Mai Chí Thọ");
        building.setWard("An Phú");
        building.setDistrict("QUAN_2");
        building.setManagerName("Hao IT");
        building.setManagerPhone("0901001000");
        building.setFloorArea(500L);
        building.setLevel("2");
        building.setPrice(25L);
        building.setNumberOfBasement(2L);
        building.setTypeCode("NOI_THAT");
        Building savedBuilding = buildingRepository.saveAndFlush(building);
        AssignmentBuildingDTO assignmentBuildingDTO = new AssignmentBuildingDTO();
        assignmentBuildingDTO.setBuildingId(savedBuilding.getId());
        assignmentBuildingDTO.setStaffIds(List.of(1L, 2L, 3L));
        //assert
        Assertions.assertDoesNotThrow(() -> buildingService.assignBuilding(assignmentBuildingDTO));
    }
}
