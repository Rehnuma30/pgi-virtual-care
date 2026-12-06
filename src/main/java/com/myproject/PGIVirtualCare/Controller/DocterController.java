package com.myproject.PGIVirtualCare.Controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.myproject.PGIVirtualCare.Model.Appointment;
import com.myproject.PGIVirtualCare.Model.Prescription;
import com.myproject.PGIVirtualCare.Model.Users;
import com.myproject.PGIVirtualCare.Repository.AppointmentRepository;
import com.myproject.PGIVirtualCare.Repository.PrescriptionRepository;
import com.myproject.PGIVirtualCare.Repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Docter")
public class DocterController {
	
	@Autowired
	private HttpSession session;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private AppointmentRepository appointmentRepo;
	
	@Autowired
	private PrescriptionRepository  prescriptionRepo;
	
	
	@GetMapping("/DocterDashboard")
	public String ShowPatientDashboard(){
		
		if(session.getAttribute("loggedInDocter")==null) {
			return "redirect:/DocterLogin";
		}
	
		return "Docter/DocterDashboard";
	}
	
	   @GetMapping("/ChangePassword")
	  	public String ShowChangePassword()
	    	{
	          if(session.getAttribute("loggedInDocter") ==null)
	          {
	          	return "redirect:/DocterLogin";
	          }
	          	
	  		return "Docter/ChangePassword";
	  	}
	   
	   @PostMapping("/ChangePassword")
		public String ChangePassword(HttpServletRequest request, RedirectAttributes attributes) {
			try {
				String oldPass = request.getParameter("oldPassword");
				String newPass = request.getParameter("newPassword");
				String confirmPass = request.getParameter("confirmPassword");
				if (!newPass.equals(confirmPass)) {
					attributes.addFlashAttribute("msg", "New Password and Confirm Password are not Same");
					return "redirect:/Docter/ChangePassword";
				}

				Users docter = (Users) session.getAttribute("loggedInDocter");

				if (oldPass.equals(docter.getPassword())) {

					docter.setPassword(confirmPass);
					userRepo.save(docter);
					session.removeAttribute("loggedInDocter");
					attributes.addFlashAttribute("msg", "Password successfully Changed");
					return "redirect:/DocterLogin";

				} else {
					attributes.addFlashAttribute("msg", "Invalid Old Password");
				}

				return "redirect:/Docter/ChangePassword";
			} catch (Exception e) {
				attributes.addFlashAttribute("msg", "Error : " + e.getLocalizedMessage());
				return "redirect:/Docter/ChangePassword";

			}

		}
	   
	   
	   
	// View Appointments

		@GetMapping("/ViewAppointments")
		public String ShowViewAppointments(Model model){
			
			if(session.getAttribute("loggedInDocter")==null) {
				return "redirect:/DocterLogin";
			}
		
			Users docter = (Users) session.getAttribute("loggedInDocter");
			
			List<Appointment> appList = appointmentRepo.findAllByDocter(docter);
			model.addAttribute("appList", appList);
			return "Docter/ViewAppointments";
		}
		
		@GetMapping("/WritePrescription")
		public String ShowWritePrescription(@RequestParam("id") long id, Model model)
		{
			
			if(session.getAttribute("loggedInDocter")==null) {
				return "redirect:/DocterLogin";
			}
			
			Appointment appointment = appointmentRepo.findById(id).get();
			model.addAttribute("appointment", appointment);
			
			Prescription prescription = new Prescription();
			model.addAttribute("prescription", prescription);
		
			return "Docter/WritePrescription";
		}
		
		@PostMapping("/WritePrescription")
		public String WritePrescription(@ModelAttribute Prescription prescription, RedirectAttributes attributes, @RequestParam("appointmentId") long appointmentId)
		{
			try {
				Appointment appointment = appointmentRepo.findById(appointmentId).get();
				
				prescription.setAppointment(appointment);
				prescription.setPrescriptionDate(LocalDateTime.now());
				prescriptionRepo.save(prescription);
				attributes.addFlashAttribute("msg", "Prescription Successfully Submitted");
				return "redirect:/Docter/ViewAppointments";
				
			} catch (Exception e) {
				
				attributes.addFlashAttribute("msg", e.getMessage());
				return "redirect:/Docter/WritePrescription?id="+appointmentId;
			}
		}

	
	@GetMapping("/Logout")
	public String logout(RedirectAttributes attributes)
	{
		session.removeAttribute("loggedInDocter");
		attributes.addFlashAttribute("msg", "logged out successfully");
		return "redirect:/DocterLogin";
	}
}
