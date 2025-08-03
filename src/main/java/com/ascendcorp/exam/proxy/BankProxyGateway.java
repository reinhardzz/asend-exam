package com.ascendcorp.exam.proxy;

import com.ascendcorp.exam.model.dto.inquiry.response.TransferResponse;
import com.ascendcorp.exam.model.dto.inquiry.request.InquiryRequest;
import org.springframework.stereotype.Component;

@Component
public class BankProxyGateway {

    public TransferResponse requestTransfer(
            InquiryRequest inquiryRequest) {

        return new TransferResponse();
    }
}

