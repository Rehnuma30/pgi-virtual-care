package com.myproject.PGIVirtualCare.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myproject.PGIVirtualCare.Model.Appointment;
import com.myproject.PGIVirtualCare.Model.Users;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	List<Appointment> findAllByPatient(Users patient);

	List<Appointment> findAllByDocter(Users docter);

}
