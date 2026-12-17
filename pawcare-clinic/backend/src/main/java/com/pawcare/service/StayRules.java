package com.pawcare.service;

/** Money rules in integer VND, free of framework code so they can be tested with plain javac. */
public final class StayRules {
  public static final int MAX_RESCHEDULES = 2;

  private StayRules() {
  }

  /** daysNotice = old check-in date - TODAY. Callers must reject negative values first. */
  public static int rescheduleFee(int totalPrice, long daysNotice) {
    if (daysNotice < 0) {
      throw new IllegalArgumentException("daysNotice must not be negative");
    }
    if (daysNotice >= 3) {
      return 0;
    }
    return percentOf(totalPrice, daysNotice == 0 ? 30 : 15);
  }

  private static int percentOf(int amount, int percent) {
    return (int) ((amount * (long) percent + 50) / 100);
  }
}
