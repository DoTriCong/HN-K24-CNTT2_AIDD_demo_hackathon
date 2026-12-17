package com.pawcare.service;

import com.pawcare.dto.CreateStayRequest;
import com.pawcare.exception.ApiException;
import com.pawcare.model.KennelType;
import com.pawcare.model.Stay;
import com.pawcare.model.StayStatus;
import com.pawcare.repository.StayRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class StayService {
  private final StayRepository stayRepository;
  private final CapacityGuard capacityGuard;
  private final LocalDate today;

  public StayService(StayRepository stayRepository, CapacityGuard capacityGuard,
      @Value("${pawcare.today}") String today) {
    this.stayRepository = stayRepository;
    this.capacityGuard = capacityGuard;
    this.today = LocalDate.parse(today);
  }

  @Transactional(readOnly = true)
  public List<Stay> search(String petName, String status) {
    String keyword = petName == null ? "" : petName.strip().toLowerCase(Locale.ROOT);
    StayStatus wanted = parseStatus(status);
    return stayRepository.findAll(Sort.by("id")).stream()
        .filter(stay -> wanted == null || stay.getStatus() == wanted)
        .filter(stay -> stay.getPetName().toLowerCase(Locale.ROOT).contains(keyword))
        .toList();
  }

  public Stay create(CreateStayRequest request) {
    String petName = InputParser.name(request.petName(), "petName");
    String ownerName = InputParser.name(request.ownerName(), "ownerName");
    KennelType kennelType = parseKennelType(request.kennelType());
    LocalDate checkInDate = InputParser.date(request.checkInDate(), "checkInDate");
    if (checkInDate.isBefore(today)) {
      throw ApiException.badRequest("checkInDate không được trước ngày hệ thống " + today);
    }
    if (!(request.nights() instanceof Integer nights) || nights < 1 || nights > 30) {
      throw ApiException.badRequest("nights phải là số nguyên từ 1 đến 30");
    }
    capacityGuard.requireFreeSlot(kennelType, checkInDate);
    return stayRepository.save(new Stay(petName, ownerName, kennelType, checkInDate, nights));
  }

  public Stay cancel(Long id) {
    Stay stay = lockBooked(id, "huỷ");
    stay.cancel();
    return stay;
  }

  private Stay lockBooked(Long id, String action) {
    Stay stay = stayRepository.findByIdForUpdate(id)
        .orElseThrow(() -> ApiException.notFound("Không tìm thấy đơn #" + id));
    if (stay.getStatus() != StayStatus.BOOKED) {
      throw ApiException.conflict("Chỉ " + action + " được đơn BOOKED, đơn #" + id + " đang " + stay.getStatus());
    }
    return stay;
  }

  private static StayStatus parseStatus(String raw) {
    if (raw == null || raw.isEmpty()) {
      return null;
    }
    try {
      return StayStatus.valueOf(raw);
    } catch (IllegalArgumentException ex) {
      throw ApiException.badRequest("status phải là BOOKED, CANCELLED hoặc COMPLETED");
    }
  }

  private static KennelType parseKennelType(String raw) {
    for (KennelType type : KennelType.values()) {
      if (type.name().equals(raw)) {
        return type;
      }
    }
    throw ApiException.badRequest("kennelType phải là SMALL hoặc LARGE");
  }
}
