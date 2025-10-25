import java.io.File;
import java.io.FileOutputStream;
import java.util.Properties;
import java.util.Scanner;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

public class Employees {
    int empid;
    String empname, department, email;
    double basicsalary, allowance, netsalary;

    // 🔹 Constructor
    public Employees(int empid, String empname, String department, String email, double basicsalary) {
        this.empid = empid;
        this.empname = empname;
        this.department = department;
        this.email = email;
        this.basicsalary = basicsalary;
    }

    // 🔹 Calculate allowance
    void salary() {
        if (department.equalsIgnoreCase("Student")) {
            allowance = 0.09 * basicsalary;
        } else if (department.equalsIgnoreCase("manager")) {
            allowance = 0.14 * basicsalary;
        } else if (department.equalsIgnoreCase("sales")) {
            allowance = 0.16 * basicsalary;
        } else if (department.equalsIgnoreCase("JavaTrainer")) {
            allowance = 0.23 * basicsalary;
        } else {
            allowance = 0.06 * basicsalary;
        }
    }

    // 🔹 Calculate net salary
    void calculate() {
        netsalary = basicsalary + allowance;
    }

    // 🔹 Display details in console
    void display() {
        System.out.println("*************************");
        System.out.println("Employee ID: " + empid);
        System.out.println("Employee Name: " + empname);
        System.out.println("Department: " + department);
        System.out.println("Email: " + email);
        System.out.println("Basic Salary: " + basicsalary);
        System.out.println("Allowance: " + allowance);
        System.out.println("Net Salary: " + netsalary);
        System.out.println("*************************");
    }

    // 🔹 Generate PDF salary slip
    void generate() {
        try {
            // Path to your PDFs folder
            String folderPath = "C:\\Users\\ppm\\eclipse-workspace\\Arrays\\src\\PDFs";
            new File(folderPath).mkdirs(); // ensure folder exists

            String filename = empname + "_Salary_slip.pdf";
            String fullPath = folderPath + "\\" + filename;

            Document document = new Document();
            // ✅ Save in the correct folder
            PdfWriter.getInstance(document, new FileOutputStream(fullPath));
            document.open();

            document.add(new Paragraph("Employee Salary Slip\n\n"));
            document.add(new Paragraph("Employee ID: " + empid));
            document.add(new Paragraph("Employee Name: " + empname));
            document.add(new Paragraph("Department: " + department));
            document.add(new Paragraph("Email: " + email));
            document.add(new Paragraph("Basic Salary: " + basicsalary));
            document.add(new Paragraph("Allowance: " + allowance));
            document.add(new Paragraph("Net Salary: " + netsalary));

            document.close();
            System.out.println("✅ PDF created for " + empname + " at: " + fullPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 Send email with attachment
    void sendEmail(String senderEmail, String senderPassword) {
        String folderPath = "C:\\Users\\ppm\\eclipse-workspace\\Arrays\\src\\PDFs";
        String filename = empname + "_Salary_slip.pdf";
        String fullPath = folderPath + "\\" + filename;

        String to = email;
        String subject = "Your Salary Slip";
        String body = "Dear " + empname + ",\n\nPlease find your salary slip attached.\n\nRegards,\nHR Team";

        Properties p = new Properties();
        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.starttls.enable", "true");
        p.put("mail.smtp.host", "smtp.gmail.com");
        p.put("mail.smtp.port", "587");

        Session session = Session.getInstance(p, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, senderPassword);
            }
        });

        try {
            // Create message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);

            // Body part
            MimeBodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setText(body);

            // Attachment part
            MimeBodyPart attachmentPart = new MimeBodyPart();
            File pdfFile = new File(fullPath);
            if (!pdfFile.exists()) {
                System.out.println("❌ File not found: " + pdfFile.getAbsolutePath());
                return;
            }
            attachmentPart.attachFile(pdfFile);

            // Combine body + attachment
            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(messageBodyPart);
            multipart.addBodyPart(attachmentPart);

            message.setContent(multipart);

            // Send email
            Transport.send(message);
            System.out.println("📧 Email sent successfully to " + email);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 Main method
    public static void main(String[] args) {
        Scanner din = new Scanner(System.in);

        System.out.print("How many Employee data: ");
        int n = din.nextInt();

        Employees[] E = new Employees[n];

        for (int i = 0; i < n; i++) {
            System.out.println("\nEnter details for Employee " + (i + 1));
            System.out.print("Enter empid: ");
            int empid = din.nextInt();
            System.out.print("Enter empname: ");
            String empname = din.next();
            System.out.print("Enter department: ");
            String department = din.next();
            System.out.print("Enter Email: ");
            String email = din.next();
            System.out.print("Enter basicsalary: ");
            double basicsalary = din.nextDouble();

            E[i] = new Employees(empid, empname, department, email, basicsalary);
        }

        System.out.println("\nEnter your company Gmail (sender): ");
        String sender = din.next();
        System.out.println("Enter your app password: ");
        String pass = din.next();

        // Process each employee
        for (int i = 0; i < n; i++) {
            E[i].salary();
            E[i].calculate();
            E[i].display();
            E[i].generate();
            E[i].sendEmail(sender, pass);
        }

        din.close();
        System.out.println("\n✅ All operations completed successfully!");
    }
}
