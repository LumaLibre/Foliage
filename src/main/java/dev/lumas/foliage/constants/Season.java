package dev.lumas.foliage.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.MonthDay;

import static java.time.Month.DECEMBER;
import static java.time.Month.JUNE;
import static java.time.Month.MARCH;
import static java.time.Month.SEPTEMBER;

@Getter
@Accessors(fluent = true)
@AllArgsConstructor
public enum Season {
    SPRING("spring", MonthDay.of(MARCH, 4)),
    SUMMER("summer", MonthDay.of(JUNE, 4)),
    FALL("fall", MonthDay.of(SEPTEMBER, 4)),
    WINTER("winter", MonthDay.of(DECEMBER, 4));

    public static Season CURRENT = current();

    private final String id;
    private final MonthDay start;


    public static Season current() {
        return at(LocalDate.now());
    }


    public static Season at(LocalDate date) {
        MonthDay day = MonthDay.from(date);
        Season active = WINTER;
        for (Season season : values()) {
            if (!day.isBefore(season.start)) {
                active = season;
            }
        }
        return active;
    }
}
