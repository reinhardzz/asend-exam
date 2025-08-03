package com.ascendcorp.exam.proxy;

import com.ascendcorp.exam.model.TransferResponse;
import com.ascendcorp.exam.model.dto.inquiry.request.InquiryRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class BankProxyGateway {

    public TransferResponse requestTransfer(
            InquiryRequest inquiryRequest) {

        return new TransferResponse();
    }
}

