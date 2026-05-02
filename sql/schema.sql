SQL> create table USERS(user_id number(30) PRIMARY KEY, name varchar2(30), email varchar2(30) UNIQUE, password varchar2(35), role varchar2(20), status varchar2(20));

Table created.

SQL> create table COMPANY(company_id number(20) PRIMARY KEY, company_name varchar2(35), website varchar2(35), approved varchar2(10));

Table created.                                                                       
                                                                                
SQL> create table STUDENT(user_id number(30) PRIMARY KEY, roll_no varchar2(20) UNIQUE NOT NULL,branch varchar2(20) NOT NULL, cgpa number(3,2), phone varchar2(15), backlogs number(5), profile_completion number(5), FOREIGN KEY (user_id) references USERS(user_id));

Table created.

SQL> create table STUDENT_SKILL(user_id number(30), skill varchar2(20), FOREIGN KEY (user_id) references STUDENT(user_id), PRIMARY KEY(user_id,skill));

Table created.
                                                                          
SQL> create table RECRUITERS(user_id number(30),company_id number(20), FOREIGN KEY(user_id) references USERS(user_id), FOREIGN KEY(company_id) references COMPANY(company_id));

Table created.

SQL> create table DRIVE(drive_id number(20) PRIMARY KEY, company_id number(20), job_role varchar2(10), package number(20), location varchar2(30), drive_date DATE, FOREIGN KEY(company_id) references COMPANY(company_id));

Table created.

SQL> create table DRIVE_BRANCH(drive_id number(20), branch varchar2(10), FOREIGN KEY(drive_id) references DRIVE(drive_id), PRIMARY KEY(drive_id, branch));

Table created.                                                                        

SQL> create table CRITERIA(drive_id number(20) PRIMARY KEY, min_cgpa number(3,2), max_backlogs number(15), FOREIGN KEY(drive_id) references DRIVE(drive_id));

Table created.

SQL> create table APPLICATION(user_id number(30), drive_id number(20), applied_date DATE, status varchar2(20), PRIMARY KEY(user_id, drive_id), FOREIGN KEY(user_id) references STUDENT(user_id), FOREIGN KEY(drive_id) references DRIVE(drive_id));

Table created.

SQL> create table ROUND(drive_id number(20), round_name varchar2(20), round_order number(5), PRIMARY KEY(drive_id, round_name), FOREIGN KEY(drive_id) references DRIVE(drive_id));

Table created.

SQL> create table OFFER(user_id number(30), drive_id number(20), package number(25), offer_date DATE, PRIMARY KEY(user_id,drive_id), FOREIGN KEY (user_id) references STUDENT (user_id), FOREIGN KEY (drive_id) references DRIVE(drive_id));

Table created.
                                                 

SQL> create table RESUME(resume_id number(10) PRIMARY KEY, user_id number(30), file_path varchar2(35), upload_date DATE, FOREIGN KEY (user_id) references STUDENT(user_id));

Table created.

SQL> create table INTERVIEW_EXPERIENCE( user_id number(30), content varchar2(35), posted_date DATE, PRIMARY KEY(user_id, posted_date), FOREIGN KEY(user_id) references STUDENT(user_id));

Table created.

SQL> create table NOTIFICATION(user_id number(30), message varchar2(30), is_read varchar2(5), created_at DATE, PRIMARY KEY (user_id, created_at), FOREIGN KEY (user_id) references USERS(user_id));

Table created.