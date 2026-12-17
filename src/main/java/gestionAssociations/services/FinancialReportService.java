package gestionAssociations.services;

public interface FinancialReportService {

    byte[] generatePdf(Long associationId);

    byte[] generateExcel(Long associationId);
}