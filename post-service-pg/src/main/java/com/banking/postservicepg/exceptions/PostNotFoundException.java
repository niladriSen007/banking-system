package com.banking.postservicepg.exceptions;

public class PostNotFoundException
		extends RuntimeException {

	public PostNotFoundException(String message) {
		super(message);
	}
}