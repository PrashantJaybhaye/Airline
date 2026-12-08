MERGE INTO login (username, password) KEY (username) VALUES ('admin', 'admin');

MERGE INTO flight (f_code, f_name, source, destination) KEY (f_code) VALUES ('1001', 'AI-101', 'Delhi', 'Mumbai');
MERGE INTO flight (f_code, f_name, source, destination) KEY (f_code) VALUES ('1002', 'AI-102', 'Mumbai', 'Bengaluru');
MERGE INTO flight (f_code, f_name, source, destination) KEY (f_code) VALUES ('1003', 'AI-103', 'Delhi', 'Bengaluru');
MERGE INTO flight (f_code, f_name, source, destination) KEY (f_code) VALUES ('1004', 'AI-104', 'Chennai', 'Kolkata');
MERGE INTO flight (f_code, f_name, source, destination) KEY (f_code) VALUES ('1005', 'AI-105', 'Hyderabad', 'Delhi');

MERGE INTO passenger (name, nationality, phone, address, aadhar, gender) KEY (aadhar) VALUES ('Aarav Sharma', 'Indian', '9876543210', 'New Delhi', '123456789012', 'Male');
MERGE INTO passenger (name, nationality, phone, address, aadhar, gender) KEY (aadhar) VALUES ('Priya Nair', 'Indian', '9876501234', 'Mumbai', '234567890123', 'Female');
