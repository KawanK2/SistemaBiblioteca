package app;

import java.sql.*;
import java.util.*;

public class TesteDriver {

    public static void main(String[] args) {

        Enumeration<Driver> drivers = DriverManager.getDrivers();

        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();

            System.out.println(
                "Driver encontrado: " +
                driver.getClass().getName()
            );
        }
    }
}
