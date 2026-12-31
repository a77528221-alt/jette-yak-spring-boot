/**
 * 역할: 식약처 e약은요 시험·전체 동기화를 실행하는 관리자 API
 * 권한 기준: 관리자만 사용 (SecurityConfig에서 확인)
 */
package com.app.easydrug.controller;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import com.app.easydrug.service.EasyDrugService;
@RestController
public class EasyDrugController {
    private final EasyDrugService medicationService;
    public EasyDrugController(EasyDrugService medicationService) { this.medicationService = medicationService; }
    @PostMapping({"/api/admin/data/easy/test", "/medications/easy-sync-test"})
    public ResponseEntity<Map<String,Object>> syncEasyMedicationTest() {
        int count = medicationService.syncEasyMedicationTest();
        return ResponseEntity.ok(Map.of("count", count, "message", count + "건 e약은요 테스트 동기화를 완료했습니다."));
    }

    @PostMapping({"/api/admin/data/easy/all", "/medications/easy-sync-all"})
    public ResponseEntity<Map<String,Object>> syncEasyMedicationAll() {
        int count = medicationService.syncEasyMedicationAll();
        return ResponseEntity.ok(Map.of("count", count, "message", count + "건 e약은요 전체 동기화를 완료했습니다."));
    }
}
