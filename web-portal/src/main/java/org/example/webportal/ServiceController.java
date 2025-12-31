package org.example.webportal;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ServiceController {

    private final RestTemplate restTemplate;

    @Value("${service.directory.base-url}")
    private String serviceDirectoryBaseUrl;

    @Value("${booking.base-url}")
    private String bookingBaseUrl;

    @Value("${queue.base-url}")
    private String queueBaseUrl;

    // Liste des services
    // org.example.webportal.controller.ServiceController
    @GetMapping("/services")
    public String listServices(Model model, HttpSession session) {
        String token = (String) session.getAttribute("JWT_TOKEN");
        if (token == null) {
            return "redirect:/login";
        }

        String url = serviceDirectoryBaseUrl + "/services";
        ServiceDto[] services = restTemplate.getForObject(url, ServiceDto[].class);
        List<ServiceDto> list = services != null ? Arrays.asList(services) : List.of();
        model.addAttribute("services", list);
        return "services";
    }


    // Formulaire de prise de rendez-vous
    @GetMapping("/bookings/new")
    public String showBookingForm(@RequestParam("serviceId") Long serviceId,
                                  Model model) {
        // Récupérer les infos du service pour les afficher
        String url = serviceDirectoryBaseUrl + "/services/" + serviceId;
        ServiceDto service = restTemplate.getForObject(url, ServiceDto.class);

        BookingDto booking = new BookingDto();
        booking.setServiceId(serviceId);

        model.addAttribute("service", service);
        model.addAttribute("booking", booking);

        return "booking-form"; // templates/booking-form.html
    }

    // Soumission du formulaire de réservation
    @PostMapping("/bookings")
    public String createBooking(@ModelAttribute("booking") BookingDto booking,
                                HttpSession session,
                                Model model) {
        String token = (String) session.getAttribute("JWT_TOKEN");
        Long currentUserId = (Long) session.getAttribute("CURRENT_USER_ID");

        if (token == null || currentUserId == null) {
            return "redirect:/login";
        }

        booking.setUserId(currentUserId); // ou String.valueOf(currentUserId)

        String url = bookingBaseUrl + "/bookings";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.set("Content-Type", "application/json");

        HttpEntity<BookingDto> requestEntity = new HttpEntity<>(booking, headers);

        ResponseEntity<BookingDto> response =
                restTemplate.postForEntity(url, requestEntity, BookingDto.class);

        BookingDto created = response.getBody();
        model.addAttribute("booking", created);

        return "booking-success";
    }

    @GetMapping("/my-bookings")
    public String myBookings(HttpSession session, Model model) {
        String token = (String) session.getAttribute("JWT_TOKEN");
        Long currentUserId = (Long) session.getAttribute("CURRENT_USER_ID");

        if (token == null || currentUserId == null) {
            return "redirect:/login";
        }

        Long userId =  currentUserId; // même format que tu utilises en création

        String url = bookingBaseUrl + "/bookings?userId=" + userId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<BookingDto[]> response =
                restTemplate.exchange(url, HttpMethod.GET, requestEntity, BookingDto[].class);

        List<BookingDto> bookings = response.getBody() != null
                ? Arrays.asList(response.getBody())
                : List.of();

        model.addAttribute("bookings", bookings);
        return "my-bookings"; // templates/my-bookings.html
    }

    @PostMapping("/bookings/{id}/checkin")
    public String checkIn(@PathVariable("id") Long bookingId,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        if (token == null) {
            return "redirect:/login";
        }

        String url = queueBaseUrl + "/queues/checkin";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.set("Content-Type", "application/json");

        Map<String, Long> payload = Map.of("bookingId", bookingId);
        HttpEntity<Map<String, Long>> request = new HttpEntity<>(payload, headers);

        try {
            restTemplate.exchange(url, HttpMethod.POST, request, Void.class);
            redirectAttributes.addFlashAttribute("message", "Check-in effectué avec succès.");
        } catch (HttpClientErrorException e) {
            // 400, 404, 409, etc.
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Impossible de faire le check-in : " + e.getStatusCode()
            );
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Erreur technique lors du check-in."
            );
        }

        return "redirect:/my-bookings";
    }



}
