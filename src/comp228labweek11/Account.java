package comp228labweek11;

import java.math.BigDecimal;

public class Account {
	private final int accountId;
	private final String accountNumber, customerName;
	private final BigDecimal balance;
	
	public Account(int accountId, String accountNumber, String customerName, BigDecimal balance) {
		this.accountId = accountId;
		this.accountNumber = accountNumber;
		this.customerName = customerName;
		this.balance = balance;
	}
		
		public int getaccountId() {
			return accountId;
		}
		
		public String getaccountNumber() {return accountNumber;}
		
		public String getcustomerName() {return customerName;}
		
		public BigDecimal getBalance() {return balance;}
	}



