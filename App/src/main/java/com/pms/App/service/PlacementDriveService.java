package com.pms.App.service;


import java.util.List;

import org.springframework.stereotype.Service;

import com.pms.App.model.PlacementDrive;
import com.pms.App.repository.PlacementDriveRepository;
@Service
public class PlacementDriveService{
    private final PlacementDriveRepository repository;

    public PlacementDriveService(PlacementDriveRepository repository) {
        this.repository = repository;
    }
    public int createDrive(PlacementDrive drive) {
        return repository.saveDrive(drive);
    }

    public List<PlacementDrive> getAllDrives() {
        return repository.getAllDrives();
    }

    public PlacementDrive getDriveById(Long id) {
        return repository.getDriveById(id);
    }


    public int updateDrive(Long id, PlacementDrive drive) {
        return repository.updateDrive(id, drive);
    }

    public int deleteDrive(Long id) {
        return repository.deleteDrive(id);
    }

}