package com.hostel.management.service;

import com.hostel.management.dto.HostelStudentDTO;
import com.hostel.management.exception.ResourceNotFoundException;
import com.hostel.management.model.HostelStudent;
import com.hostel.management.model.Room;
import com.hostel.management.repository.HostelRepository;
import com.hostel.management.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HostelServiceTest {

    @Mock
    private HostelRepository hostelRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private HostelService hostelService;

    private HostelStudentDTO validDto;

    @BeforeEach
    void setUp() {
        validDto = new HostelStudentDTO(null, "Aarav Sharma", "A-101",
                LocalDate.of(2026, 1, 15), 50000.0, 30000.0, null);
    }

    @Test
    void addStudent_calculatesPendingFeesCorrectly() {
        Room room = new Room(1L, "A-101", "Double", 2, "1st", "");
        when(roomRepository.findByRoomNumber("A-101")).thenReturn(Optional.of(room));
        when(hostelRepository.countByRoomNumber("A-101")).thenReturn(0L);
        when(hostelRepository.save(any(HostelStudent.class))).thenAnswer(inv -> {
            HostelStudent s = inv.getArgument(0);
            s.setStudentId(1L);
            return s;
        });

        HostelStudentDTO saved = hostelService.addStudent(validDto);

        assertEquals(20000.0, saved.getPendingFees());
        assertEquals("PARTIALLY PAID", saved.getPaymentStatus());
        verify(hostelRepository, times(1)).save(any(HostelStudent.class));
    }

    @Test
    void addStudent_throwsWhenFeesPaidExceedsTotalFees() {
        validDto.setFeesPaid(60000.0);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> hostelService.addStudent(validDto));
        assertTrue(ex.getMessage().contains("cannot exceed total fees"));
    }

    @Test
    void addStudent_throwsWhenRoomAtFullCapacity() {
        Room room = new Room(1L, "A-101", "Single", 1, "1st", "");
        when(roomRepository.findByRoomNumber("A-101")).thenReturn(Optional.of(room));
        when(hostelRepository.countByRoomNumber("A-101")).thenReturn(1L);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> hostelService.addStudent(validDto));
        assertTrue(ex.getMessage().contains("full capacity"));
    }

    @Test
    void getStudentById_throwsResourceNotFoundWhenMissing() {
        when(hostelRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> hostelService.getStudentById(999L));
    }

    @Test
    void getStudentsByAdmissionDateRange_throwsWhenStartAfterEnd() {
        LocalDate start = LocalDate.of(2026, 12, 31);
        LocalDate end = LocalDate.of(2026, 1, 1);

        assertThrows(IllegalArgumentException.class,
                () -> hostelService.getStudentsByAdmissionDateRange(start, end));
    }
}
