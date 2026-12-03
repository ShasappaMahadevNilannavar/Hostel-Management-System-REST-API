package com.hostel.management.service;

import com.hostel.management.dto.FeePaymentDTO;
import com.hostel.management.dto.RoomDTO;
import com.hostel.management.model.FeePayment;
import com.hostel.management.model.HostelStudent;
import com.hostel.management.model.Room;
import com.hostel.management.repository.FeePaymentRepository;
import com.hostel.management.repository.HostelRepository;
import com.hostel.management.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomAndFeeServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private HostelRepository hostelRepository;

    @Mock
    private FeePaymentRepository feePaymentRepository;

    private RoomService roomService;
    private FeePaymentService feePaymentService;

    @BeforeEach
    void setUp() {
        HostelService hostelService = new HostelService(hostelRepository, roomRepository);
        roomService = new RoomService(roomRepository, hostelRepository, hostelService);
        feePaymentService = new FeePaymentService(feePaymentRepository, hostelRepository);
    }

    @Test
    void addRoom_throwsWhenDuplicateRoomNumber() {
        when(roomRepository.existsByRoomNumber("A-101")).thenReturn(true);
        RoomDTO dto = new RoomDTO(null, "A-101", "Double", 2, "1st", "", 0);

        assertThrows(IllegalArgumentException.class, () -> roomService.addRoom(dto));
    }

    @Test
    void getAllRooms_calculatesOccupancyFromStudents() {
        Room room = new Room(1L, "A-101", "Double", 2, "1st", "");
        when(roomRepository.findAll()).thenReturn(List.of(room));
        when(hostelRepository.countByRoomNumber("A-101")).thenReturn(1L);

        List<RoomDTO> rooms = roomService.getAllRooms();

        assertEquals(1, rooms.size());
        assertEquals(1, rooms.get(0).getOccupiedBeds());
        assertEquals(1, rooms.get(0).getAvailableBeds());
        assertEquals("PARTIALLY_OCCUPIED", rooms.get(0).getRoomStatus());
    }

    @Test
    void recordPayment_updatesStudentBalanceAndSavesTransaction() {
        HostelStudent student = new HostelStudent(1L, "Priya", "A-102",
                LocalDate.of(2026, 2, 1), 50000.0, 20000.0, 30000.0);

        when(hostelRepository.findById(1L)).thenReturn(Optional.of(student));
        when(feePaymentRepository.save(any(FeePayment.class))).thenAnswer(inv -> {
            FeePayment p = inv.getArgument(0);
            p.setPaymentId(10L);
            return p;
        });

        FeePaymentDTO dto = new FeePaymentDTO(null, 1L, null, null, 15000.0,
                LocalDate.of(2026, 3, 1), "UPI", "Installment 2");

        FeePaymentDTO saved = feePaymentService.recordPayment(dto);

        assertEquals(10L, saved.getPaymentId());
        assertEquals(35000.0, student.getFeesPaid());
        assertEquals(15000.0, student.getPendingFees());
        verify(hostelRepository, times(1)).save(student);
    }

    @Test
    void recordPayment_throwsWhenExceedingPendingFees() {
        HostelStudent student = new HostelStudent(1L, "Priya", "A-102",
                LocalDate.of(2026, 2, 1), 50000.0, 40000.0, 10000.0);
        when(hostelRepository.findById(1L)).thenReturn(Optional.of(student));

        FeePaymentDTO dto = new FeePaymentDTO(null, 1L, null, null, 15000.0,
                LocalDate.of(2026, 3, 1), "Cash", "");

        assertThrows(IllegalArgumentException.class, () -> feePaymentService.recordPayment(dto));
    }
}
