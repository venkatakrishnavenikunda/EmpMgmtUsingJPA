package org.example.empservices;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.example.databasecreator.DatabaseCreator;
import org.example.entity.Employee;
import org.example.exceptions.EmployeeNotFoundException;

import java.util.List;
import java.util.Scanner;



public class EmpServices {

    public void start(){
        System.out.println("Going to create database");
        DatabaseCreator.createDatabase();
        EntityManagerFactory emf= Persistence.createEntityManagerFactory("kitti");
        EntityManager em= emf.createEntityManager();
        EntityTransaction et= em.getTransaction();

        et.begin();
        Employee e=new Employee();
        System.out.println("Table created");

        Scanner sc = new Scanner(System.in);

        while (true){
            System.out.println("\n===== EMPLOYEE MANAGEMENT =====");
            System.out.println("1. Insert");
            System.out.println("2. Display based on Id ");
            System.out.println("3. Display All ");
            System.out.println("4. Update the details");
            System.out.println("5. Delete");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    insert(sc);
                    break;

                case 2:
                    displayId(sc);
                    break;

                case 3:
                    displayAll(sc);
                    break;

                case 4:
                    try {
                        update(sc);
                    } catch (EmployeeNotFoundException ef) {
                        System.out.println("Error: " + ef.getMessage());
                    }
                    break;

                case 5:
                    delete(sc);
                    break;

                case 6:
                    System.out.println("Exiting...");
                    emf.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
    public static void insert(Scanner sc){
        System.out.println("Inserting");
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("kitti");
        EntityManager em = emf.createEntityManager();
        EntityTransaction et = em.getTransaction();
        et.begin();

        System.out.print("Enter emp ID: ");
        Integer id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter emp name: ");
        String name = sc.nextLine();

        System.out.print("Enter emp salary: ");
        Double salary = Double.parseDouble(sc.nextLine());

        System.out.print("Enter emp department: ");
        String dept = sc.nextLine();


        Employee emp = new Employee(id, name, salary, dept);
        em.persist(emp);

        et.commit();
        em.close();
        emf.close();
    }


    public static void update(Scanner sc) throws EmployeeNotFoundException {
        System.out.println("Updating");
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("kitti");
        EntityManager em = emf.createEntityManager();
        EntityTransaction et = em.getTransaction();
        et.begin();


        System.out.print("Enter Employee ID: ");
        Integer id=sc.nextInt();
        sc.nextLine();

        Employee emp = em.find(Employee.class, id);

        if (emp == null) {
            System.out.println("Employee not found with ID: " + id);
            et.rollback();
            em.close();
            emf.close();
            throw new EmployeeNotFoundException("Employee not foud!!!");
        }

        System.out.print("Enter New Name: ");
        String newName = sc.nextLine();

        System.out.print("Enter New Salary: ");
        Double newSalary= sc.nextDouble();
        sc.nextLine();

        System.out.println("Enter New Department: ");
        String newDept=sc.nextLine();

        emp.setName(newName);
        emp.setSalary(newSalary);
        emp.setDept(newDept);

        em.merge(emp);
        et.commit();
    }
    public static void displayId(Scanner sc) {
        System.out.println("Displaying the details");
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("kitti");
        EntityManager em = emf.createEntityManager();
        EntityTransaction et = em.getTransaction();
        et.begin();

        System.out.println("Enter id to display the details:");
        Integer id = sc.nextInt();
        sc.nextLine();

        Employee emp = em.find(Employee.class, id);

        if (emp == null) {
            System.out.println("Employee not found with ID: " + id);
        } else {
            System.out.println("===== EMPLOYEE DETAILS =====");
            System.out.println("ID      : " + emp.getId());
            System.out.println("Name    : " + emp.getName());
            System.out.println("Salary  : " + emp.getSalary());
            System.out.println("Dept    : " + emp.getDept());
        }
        em.close();
        emf.close();
    }
    public static void displayAll(Scanner sc){
        System.out.println("Displaying");
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("kitti");
        EntityManager em = emf.createEntityManager();

        // JPQL query to fetch all employees
        List<Employee> list = em.createQuery("SELECT e FROM Employee e", Employee.class).getResultList();

        if (list.isEmpty()) {
            System.out.println("No employees found.");
        } else {
            System.out.println("===== EMPLOYEE LIST =====");
            for (Employee emp : list) {
                System.out.println("----------------------------");
                System.out.println("ID       : " + emp.getId());
                System.out.println("Name     : " + emp.getName());
                System.out.println("Salary   : " + emp.getSalary());
                System.out.println("Dept     : " + emp.getDept());
            }
        }

        em.close();
        emf.close();
    }

    public static void delete(Scanner sc){
        System.out.println("Deleting");

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("kitti");
        EntityManager em = emf.createEntityManager();
        EntityTransaction et = em.getTransaction();

        System.out.print("Enter Employee ID: ");
        Integer id=sc.nextInt();
        sc.nextLine();

        et.begin();
        Employee emp = em.find(Employee.class, id);

        if (emp == null) {
            System.out.println("Employee not found with ID: " + id);
            et.rollback();
        }
        else {
            em.remove(emp);
            et.commit();
            System.out.println("Employee deleted successfully!");
        }

        em.close();
        emf.close();
    }
}
