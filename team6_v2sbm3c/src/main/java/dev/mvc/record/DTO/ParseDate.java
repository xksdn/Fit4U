package dev.mvc.record.DTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;

public class ParseDate {

  public static Timestamp parseDate(String dateStr) {
    // 1. 시간까지 오는 경우 ("2025-07-03T12:00:00" or "2025-07-03T12:00")
    DateTimeFormatter[] dateTimeFormatters = {
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,                          // "2025-07-03T12:00:00"
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),              // "2025-07-03T12:00"
    };
    for (DateTimeFormatter formatter : dateTimeFormatters) {
      try {
        LocalDateTime ldt = LocalDateTime.parse(dateStr, formatter);
        return Timestamp.valueOf(ldt);
      } catch (DateTimeParseException ignore) {
      }
    }

    // 2. 날짜만 오는 경우 ("2025-07-03")
    try {
      LocalDate ld = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
      return Timestamp.valueOf(ld.atStartOfDay());
    } catch (DateTimeParseException ignore) {
    }

    // 3. 혹시나 예상 못한 경우 에러 throw
    throw new IllegalArgumentException("날짜 형식이 올바르지 않습니다: " + dateStr);
  }
}
