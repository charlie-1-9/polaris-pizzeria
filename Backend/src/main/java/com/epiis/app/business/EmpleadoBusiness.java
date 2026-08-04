package com.epiis.app.business;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.epiis.app.dataaccess.EmpleadoRepository;
import com.epiis.app.dto.DtoEmpleado;
import com.epiis.app.entity.Empleado;

@Service
public class EmpleadoBusiness {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean insert(DtoEmpleado dto) {

        Empleado empleado = new Empleado();
        empleado.setIdEmpleado(UUID.randomUUID().toString());
        empleado.setNombre(dto.getNombre());
        // RSNF-N02: la contraseña nunca se almacena en texto plano
        empleado.setPassword(passwordEncoder.encode(dto.getPassword()));
        empleado.setCreatedAt(new Timestamp(new Date().getTime()));
        empleado.setUpdatedAt(new Timestamp(new Date().getTime()));

        empleadoRepository.save(empleado);
        return true;
    }

    public List<DtoEmpleado> getAll() {

        List<Empleado> empleados = empleadoRepository.findAll();
        List<DtoEmpleado> dtos = new ArrayList<>();

        for (Empleado e : empleados) {
            DtoEmpleado dto = new DtoEmpleado();
            dto.setIdEmpleado(e.getIdEmpleado());
            dto.setNombre(e.getNombre());
            // No se expone el hash de la contraseña en las respuestas de lectura
            dto.setPassword(null);
            dto.setCreatedAt(new Date(e.getCreatedAt().getTime()));
            dto.setUpdatedAt(new Date(e.getUpdatedAt().getTime()));
            dtos.add(dto);
        }

        return dtos;
    }
}
