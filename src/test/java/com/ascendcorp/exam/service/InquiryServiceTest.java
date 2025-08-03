package com.ascendcorp.exam.service;

import com.ascendcorp.exam.model.dto.inquiry.InquiryServiceResultDTO;
import com.ascendcorp.exam.model.dto.inquiry.response.TransferResponse;
import com.ascendcorp.exam.model.dto.inquiry.request.InquiryRequest;
import com.ascendcorp.exam.proxy.BankProxyGateway;
import com.ascendcorp.exam.service.impl.InquiryServiceImpl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.web.server.WebServerException;

import java.util.Date;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class InquiryServiceTest {

    @InjectMocks
    InquiryServiceImpl inquiryService;

    @Mock
    BankProxyGateway bankProxyGateway;

    private InquiryRequest createRequest(String transactionId, Date datetime, String channel, String bankCode, String bankNumber, double amount) {
        return new InquiryRequest(transactionId, datetime, channel, bankCode, bankNumber, amount, "rrivsffv234c", "11223xfgt");
    }

    @Test
    public void should_return500_when_noRequireValue(){
        InquiryServiceResultDTO inquiry;

        // Transaction Id
        inquiry = inquiryService.inquiry(createRequest(
                null,
                new Date(),
                "Mobile",
                "Bank001",
                "4321000",
                100d));
        assertEquals("500", inquiry.getReasonCode());

        // Datetime
        inquiry = inquiryService.inquiry(createRequest(
                "123456",
                null,
                "Mobile",
                "Bank001",
                "4321000",
                100d));
        assertEquals("500", inquiry.getReasonCode());

        // Channel
        inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                null,
                "Bank001",
                "4321000",
                100d));
        assertEquals("500", inquiry.getReasonCode());

        // BankCode
        inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                null,
                "4321000",
                100d));
        assertEquals("500", inquiry.getReasonCode());

        // BankNumber
        inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "Bank001",
                null,
                100d));
        assertEquals("500", inquiry.getReasonCode());

        // Amount
        inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "Bank001",
                "4321000",
                0d));
        assertEquals("500", inquiry.getReasonCode());
    }


    @Test
    public void should_return200_when_bankApproved(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("approved");
        transferResponse.setDescription("approved");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));
        assertNotNull(inquiry);
        assertEquals("200", inquiry.getReasonCode());
        assertEquals("approved", inquiry.getReasonDesc());
    }

    @Test
    public void should_return400_when_invalidDataWithoutDesc(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("invalid_data");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("400", inquiry.getReasonCode());
        assertEquals("General Invalid Data", inquiry.getReasonDesc());
    }


    @Test
    public void should_return1091WithReasonDesc_when_invalidDataWithDescAndCode(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("invalid_data");
        transferResponse.setDescription("100:1091:Data type is invalid.");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);
        
        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("1091", inquiry.getReasonCode());
        assertEquals("Data type is invalid.", inquiry.getReasonDesc());
    }

    @Test
    public void should_return400_when_invalidDataWithDesc(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("invalid_data");
        transferResponse.setDescription("General error.");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("400", inquiry.getReasonCode());
        assertEquals("General Invalid Data", inquiry.getReasonDesc());
    }

    @Test
    public void should_return400_when_errorAndDescIsNull(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("transaction_error");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("500", inquiry.getReasonCode());
        assertEquals("General Transaction Error", inquiry.getReasonDesc());
    }

    @Test
    public void should_return400_when_errorAndNoDescCode(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("transaction_error");
        transferResponse.setDescription("Transaction error.");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("500", inquiry.getReasonCode());
        assertEquals("General Transaction Error", inquiry.getReasonDesc());
    }

    @Test
    public void should_return400_when_errorAndDesc3Code(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("transaction_error");
        transferResponse.setDescription("100:1091:Transaction is error with code 1091.");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("1091", inquiry.getReasonCode());
        assertEquals("Transaction is error with code 1091.", inquiry.getReasonDesc());
    }

    @Test
    public void should_return400_when_errorAndDesc2Code(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("transaction_error");
        transferResponse.setDescription("1092:Transaction is error with code 1092.");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("1092", inquiry.getReasonCode());
        assertEquals("Transaction is error with code 1092.", inquiry.getReasonDesc());
    }

    @Test
    public void should_return400_when_errorAndDescCode98(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("transaction_error");
        transferResponse.setDescription("98:Transaction is error with code 98.");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("98", inquiry.getReasonCode());
        assertEquals("Transaction is error with code 98.", inquiry.getReasonDesc());
    }

    @Test
    public void should_return501_when_unknownAndWithoutDesc(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("unknown");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("501", inquiry.getReasonCode());
        assertEquals("General Invalid Data", inquiry.getReasonDesc());
    }

    @Test
    public void should_return501_when_unknownAndDesc(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("unknown");
        transferResponse.setDescription("5001:Unknown error code 5001");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("5001", inquiry.getReasonCode());
        assertEquals("Unknown error code 5001", inquiry.getReasonDesc());
    }

    @Test
    public void should_return501_when_unknownAndEmptyDesc(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("unknown");
        transferResponse.setDescription("5002: ");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("5002", inquiry.getReasonCode());
        assertEquals("General Invalid Data", inquiry.getReasonDesc());
    }

    @Test
    public void should_return501_when_unknownAndTextDesc(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("unknown");
        transferResponse.setDescription("General Invalid Data code 501");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("501", inquiry.getReasonCode());
        assertEquals("General Invalid Data", inquiry.getReasonDesc());
    }

    @Test
    public void should_return504_when_errorDescNotSupport(){
        TransferResponse transferResponse = new TransferResponse();
        transferResponse.setResponseCode("not_support");
        transferResponse.setDescription("Not support");

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(transferResponse);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("504", inquiry.getReasonCode());
        assertEquals("Internal Application Error", inquiry.getReasonDesc());
    }

    @Test
    public void should_return504_when_responseNull(){

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenReturn(null);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("504", inquiry.getReasonCode());
        assertEquals("Internal Application Error", inquiry.getReasonDesc());
    }

    @Test
    public void should_return503_when_throwWebServiceException(){

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenThrow(WebServerException.class);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("504", inquiry.getReasonCode());
        assertEquals("Internal Application Error", inquiry.getReasonDesc());
    }

    @Test
    public void should_return503_when_socketTimeout(){

        WebServerException ex = new WebServerException("java.net.SocketTimeoutException error", null);

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenThrow(ex);


        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("503", inquiry.getReasonCode());
        assertEquals("Error timeout", inquiry.getReasonDesc());
    }

    @Test
    public void should_return503_when_connectionTimeout(){

        WebServerException ex = new WebServerException("Server Connection timed out", null);

        when(bankProxyGateway.requestTransfer(any(InquiryRequest.class))).thenThrow(ex);

        InquiryServiceResultDTO inquiry = inquiryService.inquiry(createRequest(
                "123456",
                new Date(),
                "Mobile",
                "BANK001",
                "4321000",
                100d));

        assertNotNull(inquiry);
        assertEquals("503", inquiry.getReasonCode());
        assertEquals("Error timeout", inquiry.getReasonDesc());
    }
}
