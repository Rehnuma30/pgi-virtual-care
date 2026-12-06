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

import com.myproject.PGIVirtualCare.API.SendAutoEmail;
import com.myproject.PGIVirtualCare.Model.Enquiry;
import com.myproject.PGIVirtualCare.Model.Users;
import com.myproject.PGIVirtualCare.Model.Users.UserRole;
import com.myproject.PGIVirtualCare.Model.Users.UserStatus;
import com.myproject.PGIVirtualCare.Repository.EnquiryRepository;
import com.myproject.PGIVirtualCare.Repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/Admin")           
public class AdminController {
	
	
	@Autowired
	private HttpSession session;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private SendAutoEmail sendAutoEmail;
	
	@Autowired
	private EnquiryRepository enquiryRepo;
	
    @GetMapping("/AdminDashboard")
	public String ShowAdminDashboard1()
	{
        if(session.getAttribute("loggedInAdmin") ==null)
        {
        	return "redirect:/AdminLogin";
        }
        	
		return "Admin/AdminDashboard";
	}
    
    @GetMapping("/ManagePatients")
    public String ShowManagePatient(Model model)
    {
    	if (session.getAttribute("loggedInAdmin")==null) {
    		return "redirect:/AdminLogin";
    	}
    	
    	List<Users> patientList = userRepo.findAllByRole(UserRole.PATIENT);
    	model.addAttribute("patientList", patientList.reversed());
    	return "Admin/ManagePatient";
    }
    
    @GetMapping("/PatientStatus")
    public String UpdatePatientStatus(@RequestParam("id") long id, RedirectAttributes attributes)
    {
    	try {
    		
    		Users patient = userRepo.findById(id).get();
    		if (patient.getStatus().equals(UserStatus.PENDING)) {
    			patient.setStatus(UserStatus.APPROVED);
    			userRepo.save(patient);
    			sendAutoEmail.SendConfirmationEmail(patient);
    		}
    		
    		else if (patient.getStatus().equals(UserStatus.APPROVED))
    		{
    			patient.setStatus(UserStatus.DISABLED);
    			userRepo.save(patient);
    		}
    		else
    		{
    			patient.setStatus(UserStatus.APPROVED);
    			userRepo.save(patient);
    		}
    		
    		
    		
    		attributes.addFlashAttribute("msg", "User status Successfully updated");
    		
			return "redirect:/Admin/ManagePatients";
		} catch (Exception e) {
			return "redirect:/Admin/ManagePatients";
		}
    }
    
    @GetMapping("/DeletePatient")
    public String DeletePatient(@RequestParam("id") long id)
    {
    	userRepo.deleteById(id);
    	return "redirect:/Admin/ManagePatients";
    }
    
    @GetMapping("/Enquiry")
    public String ShowEnquiry(Model model)
    {
    	if(session.getAttribute("loggedInAdmin")==null) {
    		return "redirect:/Adminlogin";
    	}
    	
    	List<Enquiry> enquiryList = enquiryRepo.findAll();
    	model.addAttribute("EnquiryList", enquiryList);
    	
    	return "Admin/Enquiry";
       
    }
    
    //Add Docters --> Show Page
    @GetMapping("/AddDoctors")
 	public String ShowAddDoctors(Model model)
 	{
         if(session.getAttribute("loggedInAdmin") ==null)
         {
         	return "redirect:/AdminLogin";
         }
         
         Users docter =new Users ();
         model.addAttribute("docter", docter);
         	
 		return "Admin/AddDoctors";
 	}
   
    
    @PostMapping("/AddDoctors")
    public String AddDocter(@ModelAttribute("docter") Users docter, RedirectAttributes attributes)
    {
    	try {
    		
    		if(userRepo.existsByEmail(docter.getEmail()))
    			
    		{
    			attributes.addFlashAttribute("msg", "User Already Exists with this Email");
    			return "redirect:/Admin/AddDocters";
    		}
			
    		docter.setRole(UserRole.DOCTER);
    		docter.setStatus(UserStatus.APPROVED);
    		docter.setRegDate(LocalDateTime.now());
    		userRepo.save(docter);
    		attributes.addFlashAttribute("msg", "Docter Successfully Added");
    	    
    		
    		return "redirect:/Admin/AddDoctors";
		} catch (Exception e) {
			
			attributes.addFlashAttribute("msg", "Error : "+e.getMessage());
			return "redirect:/Admin/AddDoctors";
		}
    }
    
    @GetMapping("/ChangePassword")
  	public String ShowChangePassword()
    	{
          if(session.getAttribute("loggedInAdmin") ==null)
          {
          	return "redirect:/AdminLogin";
          }
          	
  		return "Admin/ChangePassword";
  	}
    
    @PostMapping("/ChangePassword")
    public String ChangePassword(HttpServletRequest request, RedirectAttributes attributes)
    {
    	try {
    		String oldpass = request.getParameter("oldPassword");
    		String newPass = request.getParameter("newPassword");
    		String confirmpass = request.getParameter("confirmPassword");
    		
    		if(!newPass.equals(confirmpass)) {
    			attributes.addFlashAttribute("msg", "New Password and Confirm Password are not Same");
    			return "redirect:/Admin/confirmPassword";
    		}
    		
    		Users admin = (Users) session.getAttribute("loggedInAdmin");
    		
    		if(oldpass.equals(admin.getPassword())) {
    			
    			admin.setPassword(confirmpass);
    			userRepo.save(admin);
    			session.removeAttribute("loggedInAdmin");
    			attributes.addFlashAttribute("msg", "Password Succsesfully Changed");
    			return "redirect:/AdminLogin";
    		}
    		else {
    			attributes.addFlashAttribute("msg", "Invalid Old Password!");
    		}
    		
			return "redirect:/Admin/ChangePassword";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg","Error :"+e.getMessage());
			return "redirect:/Admin/ChangePassword";
		}
    }
    
    @GetMapping("/ViewAppointments")
  	public String ShowViewAppointments()
  	{
          if(session.getAttribute("loggedInAdmin") ==null)
          {
          	return "redirect:/AdminLogin";
          }
          	
  		return "Admin/ViewAppointments";
  	}
    
    @GetMapping("/ManagePrescriptions")
   	public String ShowManagePrescriptions()
   	{
           if(session.getAttribute("loggedInAdmin") ==null)
           {
           	return "redirect:/AdminLogin";
           }
           	
   		return "Admin/ManagePrescriptions";
   	}
    
    @GetMapping("/ManageMedicalReports")
   	public String ShowManageMedicalReports()
   	{
           if(session.getAttribute("loggedInAdmin") ==null)
           {
           	return "redirect:/AdminLogin";
           }
           	
   		return "Admin/ManageMedicalReports";
   	}
    
    
    
    // Logout
    @GetMapping("/Logout")
    public String Logout(RedirectAttributes attributes)
    {
    	session.removeAttribute("loggedInAdmin");
    	attributes.addFlashAttribute("msg", "Logged Out Successfully!");
    	return "redirect:/AdminLogin";
    	
    }
}  


                     