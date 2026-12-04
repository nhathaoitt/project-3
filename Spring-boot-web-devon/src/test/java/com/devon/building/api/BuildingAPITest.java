package com.devon.building.api;

import com.devon.building.api.admin.BuildingAPI;
import com.devon.building.filters.JwtTokenFilter;
import com.devon.building.model.dto.AssignmentBuildingDTO;
import com.devon.building.model.dto.BuildingDTO;
import com.devon.building.model.dto.BuildingResponseDTO;
import com.devon.building.model.dto.ResponseDTO;
import com.devon.building.service.BuildingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@WebMvcTest(BuildingAPI.class)
@AutoConfigureMockMvc(addFilters = false)
@Slf4j
public class BuildingAPITest {

    @Autowired
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @MockitoBean
    private JwtTokenFilter jwtTokenFilter;

    @MockitoBean
    private BuildingService buildingService;

    @Autowired
    private BuildingAPI buildingAPI;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void addBuilding_Fail_Validation() throws Exception {
        //set up
        BuildingDTO buildingDTO = new BuildingDTO();
        buildingDTO.setStreet("Man Thien Street");
        buildingDTO.setWard("Phuong 2");
        buildingDTO.setManagerPhone("12345678");

        //execute
        mockMvc.perform(MockMvcRequestBuilders.post("/api/buildings").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(buildingDTO))).andExpect(MockMvcResultMatchers.status().isBadRequest()).andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Failed to add Building")).andExpect(MockMvcResultMatchers.jsonPath("$.detail.length()").value(7)).andExpect(MockMvcResultMatchers.jsonPath("$.detail", Matchers.containsInAnyOrder("Name building not be blank", "District building not be blank", "NumberOfBasement not be blank", "Type code is required", "RentArea not be blank", "Phone number must not be less than 10 digits", "RentPrice not be null")));

    }

    @Test
    void addBuilding_Success() throws Exception {
        //set up
        BuildingDTO buildingDTO = new BuildingDTO();
        buildingDTO.setName("Test Building");
        buildingDTO.setDistrict("District 1");
        buildingDTO.setNumberOfBasement(5L);
        buildingDTO.setTypeCode(List.of("TANG_TRET", "NGUYEN_CAN"));
        buildingDTO.setRentArea("100,200,300");
        buildingDTO.setPrice(1000000L);
        BuildingResponseDTO responseDTO = new BuildingResponseDTO();
        responseDTO.setName("Test Building");
        responseDTO.setDistrict("District 1");
        responseDTO.setNumberOfBasement(5L);
        responseDTO.setTypeCode("TANG_TRET, NGUYEN_CAN");
        responseDTO.setRentArea("100,200,300");
        responseDTO.setPrice(1000000L);
        when(buildingService.saveBuilding(Mockito.any(BuildingDTO.class))).thenReturn(responseDTO);
        //execute
        mockMvc.perform(MockMvcRequestBuilders.post("/api/buildings").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(buildingDTO))).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Successfully added Building")).andExpect(MockMvcResultMatchers.jsonPath("$.detail").doesNotExist());
        //assert
    }

    @Test
    void updateBuilding_Fail_Validation() throws Exception {
        //set up
        BuildingDTO buildingDTO = new BuildingDTO();
        buildingDTO.setStreet("Man Thien Street");
        buildingDTO.setWard("Phuong 2");
        buildingDTO.setManagerPhone("12345678");

        //execute
        mockMvc.perform(MockMvcRequestBuilders.put("/api/buildings").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(buildingDTO))).andExpect(MockMvcResultMatchers.status().isBadRequest()).andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Failed to update Building")).andExpect(MockMvcResultMatchers.jsonPath("$.detail.length()").value(7)).andExpect(MockMvcResultMatchers.jsonPath("$.detail", Matchers.containsInAnyOrder("Name building not be blank", "District building not be blank", "NumberOfBasement not be blank", "Type code is required", "RentArea not be blank", "Phone number must not be less than 10 digits", "RentPrice not be null")));
        //assert
    }

    @Test
    void updateBuilding_Fail_Id_Null() throws Exception {
        //set up
        BuildingDTO buildingDTO = new BuildingDTO();
        buildingDTO.setName("Test Building");
        buildingDTO.setDistrict("District 1");
        buildingDTO.setNumberOfBasement(5L);
        buildingDTO.setTypeCode(List.of("TANG_TRET", "NGUYEN_CAN"));
        buildingDTO.setRentArea("100,200,300");
        buildingDTO.setPrice(1000000L);
        //execute
        mockMvc.perform(MockMvcRequestBuilders.put("/api/buildings").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(buildingDTO))).andExpect(MockMvcResultMatchers.status().isBadRequest()).andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Failed to update Building")).andExpect(MockMvcResultMatchers.jsonPath("$.detail.length()").value(1)).andExpect(MockMvcResultMatchers.jsonPath("$.detail", Matchers.contains("Updated building required id")));
        //assert

    }

    @Test
    void add_Building_Success() throws Exception {
        //set up
        BuildingDTO buildingDTO = new BuildingDTO();
        buildingDTO.setId(1L);
        buildingDTO.setName("Test Building");
        buildingDTO.setDistrict("District 1");
        buildingDTO.setNumberOfBasement(5L);
        buildingDTO.setTypeCode(List.of("TANG_TRET", "NGUYEN_CAN"));
        buildingDTO.setRentArea("100,200,300");
        buildingDTO.setPrice(1000000L);
        BuildingResponseDTO responseDTO = new BuildingResponseDTO();
        responseDTO.setName("Test Building");
        responseDTO.setDistrict("District 1");
        responseDTO.setNumberOfBasement(5L);
        responseDTO.setTypeCode("TANG_TRET, NGUYEN_CAN");
        responseDTO.setRentArea("100,200,300");
        responseDTO.setPrice(1000000L);
        when(buildingService.updateBuilding(Mockito.any(BuildingDTO.class))).thenReturn(responseDTO);
        //execute
        mockMvc.perform(MockMvcRequestBuilders.put("/api/buildings").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(buildingDTO))).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Successfully updated Building")).andExpect(MockMvcResultMatchers.jsonPath("$.detail").doesNotExist());
        //assert
    }

    @Test
    void deleteBuilding_Fail_Validation() {
        ResponseEntity<ResponseDTO> response = buildingAPI.deleteBuilding(Collections.emptyList());
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Assertions.assertEquals("Failed to delete Building", Objects.requireNonNull(response.getBody()).getMessage());
        Assertions.assertEquals(1, response.getBody().getDetail().size());
        Assertions.assertEquals("To delete building, Id is required", response.getBody().getDetail().get(0));
    }

    @Test
    void deleteBuilding_Success() {
        List<Long> ids = List.of(1L, 2L, 3L);
        doNothing().when(buildingService).deleteBuilding(ids);
        ResponseEntity<ResponseDTO> response = buildingAPI.deleteBuilding(ids);
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertEquals("Successfully deleted Building", Objects.requireNonNull(response.getBody()).getMessage());
    }

    @Test
    void assignBuilding_Fail_Validation_BuildingId_Null() throws Exception {
        AssignmentBuildingDTO assignmentBuildingDTO = new AssignmentBuildingDTO();
        assignmentBuildingDTO.setBuildingId(null);
        assignmentBuildingDTO.setStaffIds(List.of(1L, 2L, 3L));
        mockMvc.perform(MockMvcRequestBuilders.post("/api/buildings/assign").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(assignmentBuildingDTO))).andExpect(MockMvcResultMatchers.status().isBadRequest()).andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Failed to assign Building")).andExpect(MockMvcResultMatchers.jsonPath("$.detail.length()").value(1)).andExpect(MockMvcResultMatchers.jsonPath("$.detail", Matchers.contains("To assign building, BuildingId and StaffIds are required")));
    }

    @Test
    void assignBuilding_Fail_Validation_StaffIds_Null() throws Exception {
        AssignmentBuildingDTO assignmentBuildingDTO = new AssignmentBuildingDTO();
        assignmentBuildingDTO.setBuildingId(1L);
        assignmentBuildingDTO.setStaffIds(null);
        mockMvc.perform(MockMvcRequestBuilders.post("/api/buildings/assign").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(assignmentBuildingDTO))).andExpect(MockMvcResultMatchers.status().isBadRequest()).andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Failed to assign Building")).andExpect(MockMvcResultMatchers.jsonPath("$.detail.length()").value(1)).andExpect(MockMvcResultMatchers.jsonPath("$.detail", Matchers.contains("To assign building, BuildingId and StaffIds are required")));
    }

    @Test
    void assignBuilding_Success() throws Exception {
        AssignmentBuildingDTO assignmentBuildingDTO = new AssignmentBuildingDTO();
        assignmentBuildingDTO.setBuildingId(1L);
        assignmentBuildingDTO.setStaffIds(List.of(1L, 2L, 3L));
        mockMvc.perform(MockMvcRequestBuilders.post("/api/buildings/assign").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(assignmentBuildingDTO))).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Successfully assigned Building"));
    }
}
