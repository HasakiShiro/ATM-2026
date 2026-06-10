-- ATM Project Database Setup Script
-- Run this after installing MySQL to create all required tables.
-- Credentials used in code: user=root, password=root

CREATE DATABASE IF NOT EXISTS atm_project;
USE atm_project;

-- Table: userInfo
CREATE TABLE IF NOT EXISTS userInfo (
    First_Name      VARCHAR(255)    NOT NULL,
    Last_Name       VARCHAR(255)    NOT NULL,
    UUID            VARCHAR(255)      NOT NULL PRIMARY KEY,
    Hash_Pin        VARBINARY(32)   NOT NULL,
    Salt            VARBINARY(16)   NOT NULL,
    Email           VARCHAR(255)    NOT NULL
);

-- Table: account
CREATE TABLE IF NOT EXISTS account (
    Account_No          VARCHAR(255)     NOT NULL PRIMARY KEY,
    UUID                VARCHAR(255)      NOT NULL,
    Account_Type        VARCHAR(255)     NOT NULL,
    Available_Balance   DOUBLE          NOT NULL DEFAULT 0,
    Current_Balance     DOUBLE          NOT NULL DEFAULT 0,
    FOREIGN KEY (UUID) REFERENCES userInfo(UUID)
);

-- Table: transaction
CREATE TABLE IF NOT EXISTS `transaction` (
    transactionID          INT             NOT NULL AUTO_INCREMENT PRIMARY KEY,
    UUID        VARCHAR(255)      NOT NULL,
    Account_No  VARCHAR(255)     NOT NULL,
    Date        VARCHAR(255)     NOT NULL,
    Cash_In     DOUBLE          NOT NULL DEFAULT 0,
    Cash_Out    DOUBLE          NOT NULL DEFAULT 0,
    Memo        VARCHAR(255),
    FOREIGN KEY (Account_No) REFERENCES account(Account_No)
);

-- Table: limit
CREATE TABLE IF NOT EXISTS `limit` (
    Account_No                  VARCHAR(255)     NOT NULL PRIMARY KEY,
    Transfer_Limit              DOUBLE          NOT NULL DEFAULT 1000,
    Updated_TL                  DOUBLE          NOT NULL DEFAULT 1000,
    Overseas_Transfer_Limit     DOUBLE          NOT NULL DEFAULT 1000,
    Updated_Overseas_TL         DOUBLE          NOT NULL DEFAULT 1000,
    Withdraw_Limit              DOUBLE          NOT NULL DEFAULT 1000,
    Updated_WL                  DOUBLE          NOT NULL DEFAULT 1000,
    Overseas_Withdraw_Limit     DOUBLE          NOT NULL DEFAULT 1000,
    Updated_Overseas_WL         DOUBLE          NOT NULL DEFAULT 1000,
    Date                        VARCHAR(255),
    Time                        VARCHAR(255),
    FOREIGN KEY (Account_No) REFERENCES account(Account_No)
);
