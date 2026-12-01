-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema cemetery_db
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `cemetery_db` DEFAULT CHARACTER SET utf8mb4;
USE `cemetery_db`;

-- -----------------------------------------------------
-- Table `cemetery_db`.`cremation_records`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `cemetery_db`.`cremation_records` (
  `cremation_id` INT NOT NULL AUTO_INCREMENT,
  `deceased_last_name` VARCHAR(45) NOT NULL,
  `deceased_first_name` VARCHAR(45) NOT NULL,
  `deceased_middle_name` VARCHAR(45) NULL,
  `date_of_birth` DATE NOT NULL,
  `date_of_death` DATE NOT NULL,
  `date_of_cremation` DATE NOT NULL,
  `funeral_home` VARCHAR(45) NOT NULL,
  `payor_name` VARCHAR(100) NOT NULL,
  `payment_status` ENUM('Paid', 'Pending Payment') NOT NULL DEFAULT 'Pending Payment',
  PRIMARY KEY (`cremation_id`),
  CONSTRAINT `chk_cremation_death_after_birth` CHECK (`date_of_death` >= `date_of_birth`),
  CONSTRAINT `chk_cremation_after_death` CHECK (`date_of_cremation` >= `date_of_death`)
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `cemetery_db`.`burial_records`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `cemetery_db`.`burial_records` (
  `burial_id` INT NOT NULL AUTO_INCREMENT,
  `deceased_last_name` VARCHAR(45) NOT NULL,
  `deceased_first_name` VARCHAR(45) NOT NULL,
  `deceased_middle_name` VARCHAR(45) NULL,
  `date_of_birth` DATE NOT NULL,
  `date_of_death` DATE NOT NULL,
  `date_of_burial` DATE NOT NULL,
  `burial_type` ENUM('Niche', 'Apartment') NOT NULL,
  `lot_number` VARCHAR(20) NULL,
  `section` VARCHAR(50) NULL,
  `apartment_unit` VARCHAR(20) NULL,
  `payor_name` VARCHAR(100) NOT NULL,
  `payment_status` ENUM('Paid', 'Pending Payment') NOT NULL DEFAULT 'Pending Payment',
  PRIMARY KEY (`burial_id`),
  -- so the loc would be unique for each burial
  UNIQUE INDEX `uq_burial_niche_location` (`section`, `lot_number`),
  UNIQUE INDEX `uq_burial_apartment_unit` (`section`, `apartment_unit`),
  CONSTRAINT `chk_burial_death_after_birth` CHECK (`date_of_birth` IS NULL OR `date_of_death` >= `date_of_birth`),
  CONSTRAINT `chk_burial_after_death` CHECK (`date_of_burial` >= `date_of_death`),
  CONSTRAINT `chk_burial_location` CHECK ((`burial_type` = 'Niche' AND `section` IS NOT NULL AND `lot_number` IS NOT NULL AND `apartment_unit` IS NULL)
  OR (`burial_type` = 'Apartment' AND `apartment_unit` IS NOT NULL AND `lot_number` IS NULL))
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `cemetery_db`.`payment_records`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `cemetery_db`.`payment_records` (
  `payment_id` INT NOT NULL AUTO_INCREMENT,
  `payor_name` VARCHAR(100) NOT NULL,
  `payment_date` DATE NOT NULL,
  `payment_amount` DECIMAL(10,2) NOT NULL,
  `payment_type` ENUM('Niche', 'Apartment', 'Cremation') NOT NULL,
  `burial_id` INT NULL,
  `cremation_id` INT NULL,
  PRIMARY KEY (`payment_id`),
  CONSTRAINT `fk_burial_payment`
    FOREIGN KEY (`burial_id`) REFERENCES `cemetery_db`.`burial_records` (`burial_id`),
  CONSTRAINT `fk_cremation_payment`
    FOREIGN KEY (`cremation_id`) REFERENCES `cemetery_db`.`cremation_records` (`cremation_id`),
  CONSTRAINT `chk_amount_positive` CHECK (`payment_amount` > 0),
  CONSTRAINT `chk_payment_one_target` CHECK (`burial_id` IS NULL XOR `cremation_id` IS NULL),
  CONSTRAINT `chk_payment_type_match` CHECK ((`payment_type` = 'Cremation') = (`cremation_id` IS NOT NULL))
) ENGINE = InnoDB;

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;

SHOW TABLES FROM cemetery_db;
