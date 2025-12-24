class SeatLockManager {

    private final Map<String, Seat> seatMap = new ConcurrentHashMap<>();
    private final long LOCK_TIMEOUT = 5 * 60 * 1000; // 5 minutes

    public SeatLockManager(List<String> seatIds) {
        for (String id : seatIds) {
            seatMap.put(id, new Seat(id));
        }
    }
    // Seat booking = Check availability → Lock seat atomically → On payment success mark BOOKED → On failure release lock

    // STEP 1: Atomically lock the seat
    public synchronized boolean lockSeat(String seatId, String userId) {
        Seat seat = seatMap.get(seatId);

        if (seat.status == SeatStatus.BOOKED) return false;

        if (seat.status == SeatStatus.LOCKED && !isLockExpired(seat)) {
            // Locked by someone else
            if (!seat.lockOwner.equals(userId)) return false;
        }

        // Acquire lock
        seat.status = SeatStatus.LOCKED;
        seat.lockOwner = userId;
        seat.lockExpiryTime = System.currentTimeMillis() + LOCK_TIMEOUT;
        return true;
    }

    // STEP 2: Confirm booking after successful payment
    public synchronized boolean confirmBooking(String seatId, String userId) {
        Seat seat = seatMap.get(seatId);

        if (seat.status != SeatStatus.LOCKED) return false;
        if (!seat.lockOwner.equals(userId)) return false;
        if (isLockExpired(seat)) return false;

        seat.status = SeatStatus.BOOKED;
        seat.lockOwner = null;
        seat.lockExpiryTime = 0;
        return true;
    }

    // STEP 3: Release seat on payment failure or timeout
    public synchronized void releaseSeat(String seatId, String userId) {
        Seat seat = seatMap.get(seatId);

        if (seat.status == SeatStatus.LOCKED && seat.lockOwner.equals(userId)) {
            seat.status = SeatStatus.AVAILABLE;
            seat.lockOwner = null;
            seat.lockExpiryTime = 0;
        }
    }

    private boolean isLockExpired(Seat seat) {
        return System.currentTimeMillis() > seat.lockExpiryTime;
    }
}
