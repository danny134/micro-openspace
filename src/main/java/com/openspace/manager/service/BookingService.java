import org.springframework.messaging.simp.SimpMessagingTemplate;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final DeskRepository deskRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        if (request.startTime().isAfter(request.endTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start time must be before end time");
        }

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Desk desk = deskRepository.findById(request.deskId())
                .orElseThrow(() -> new EntityNotFoundException("Desk not found"));

        if (!desk.getIsActive()) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Desk is not active");
        }
        
        if (desk.getType() != null && !desk.getType().equalsIgnoreCase("DESK")) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This element (" + desk.getType() + ") cannot be booked");
        }
        
        if (desk.getFloor() != null && desk.getFloor().getOffice() != null) {
             Long deskCompanyId = desk.getFloor().getOffice().getCompany().getId();
             Long userCompanyId = user.getCompany() != null ? user.getCompany().getId() : null;

             if (!deskCompanyId.equals(userCompanyId)) {
                 throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only book desks in your company");
             }
        }

        List<Booking> overlapping = bookingRepository.findOverlappingBookings(
                request.deskId(), request.startTime(), request.endTime());

        if (!overlapping.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Desk is already booked (or locked) for this time period");
        }

        Booking booking = Booking.builder()
                .user(user)
                .desk(desk)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .status(Booking.BookingStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        BookingResponse response = new BookingResponse(
                savedBooking.getId(),
                savedBooking.getUser().getId(),
                savedBooking.getDesk().getCode(),
                savedBooking.getStartTime(),
                savedBooking.getEndTime(),
                savedBooking.getStatus()
        );
        
        // Broadcast LOCK event
        messagingTemplate.convertAndSend("/topic/bookings", response);
        
        return response;
    }
    
    @Transactional
    public BookingResponse confirmBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found"));
        
        if (!booking.getUser().getEmail().equals(userEmail)) {
             throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your booking");
        }
        
        if (booking.getStatus() == Booking.BookingStatus.CONFIRMED) {
             return mapToResponse(booking);
        }
        
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        Booking saved = bookingRepository.save(booking);
        
        BookingResponse response = mapToResponse(saved);
        messagingTemplate.convertAndSend("/topic/bookings", response); // Broadcast confirmation status update
        return response;
    }

    private BookingResponse mapToResponse(Booking b) {
        return new BookingResponse(
                b.getId(), b.getUser().getId(), b.getDesk().getCode(), b.getStartTime(), b.getEndTime(), b.getStatus()
        );
    }

    public List<BookingResponse> getMyBookings(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return bookingRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public void deleteBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found"));
        
        if (!booking.getUser().getEmail().equals(userEmail)) {
             throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own bookings");
        }
        
        Long deletedBookingId = booking.getId();
        bookingRepository.delete(booking);
        
        java.util.Map<String, Object> deletionEvent = java.util.Map.of("type", "DELETE", "bookingId", deletedBookingId);
        messagingTemplate.convertAndSend("/topic/bookings", (Object) deletionEvent);
    }
}
