package com.eduardoScremimexample.omni_commerce_api;

import com.eduardoScremimexample.omni_commerce_api.document.AuditLog;
import com.eduardoScremimexample.omni_commerce_api.dto.CreateServiceItemRequest;
import com.eduardoScremimexample.omni_commerce_api.entity.ServiceItem;
import com.eduardoScremimexample.omni_commerce_api.repository.AuditLogRepository;
import com.eduardoScremimexample.omni_commerce_api.repository.ServiceItemRepository;
import com.eduardoScremimexample.omni_commerce_api.service.ServiceItemService;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "app.security.jwt.secret=test-only-signing-secret-at-least-32-bytes-long")
@TestMethodOrder(OrderAnnotation.class)
class OmniCommerceApiApplicationTests {

	@Autowired
	private StringRedisTemplate stringRedisTemplate;

	@Autowired
	private ServiceItemService serviceItemService;

	@Autowired
	private ServiceItemRepository serviceItemRepository;

	@Autowired
	private CacheManager cacheManager;

	@Autowired
	private AuditLogRepository auditLogRepository;

	@Test
	@Order(2)
	void contextLoads() {
	}

	@Test
	@Order(1)
	void redisConnectionCachesServicesAndEvictsAfterCreate() {
		assertEquals("PONG", stringRedisTemplate.execute((RedisCallback<String>) RedisConnection::ping));

		UUID professionalId = UUID.randomUUID();
		var cache = cacheManager.getCache("activeServicesByProfessional");
		assertNotNull(cache);
		assertTrue(AopUtils.isAopProxy(serviceItemService));
		cache.clear();
		assertTrue(serviceItemService.findActiveByProfessional(professionalId).isEmpty());

		ServiceItem existing = serviceItemRepository.save(new ServiceItem(
				professionalId,
				"Existing service",
				null,
				new BigDecimal("15.00"),
				30
		));
		assertEquals(1, serviceItemRepository.findByProfessionalIdAndActiveTrue(professionalId).size());
		assertTrue(serviceItemService.findActiveByProfessional(professionalId).isEmpty());

		ServiceItem created = serviceItemService.create(new CreateServiceItemRequest(
				professionalId,
				"Test service",
				null,
				new BigDecimal("25.00"),
				30
		));
		try {
			assertEquals(2, serviceItemRepository.findByProfessionalIdAndActiveTrue(professionalId).size());
			assertEquals(2, serviceItemService.findActiveByProfessional(professionalId).size());
		} finally {
			serviceItemRepository.deleteById(existing.getId());
			serviceItemRepository.deleteById(created.getId());
			cache.clear();
		}
	}

	@Test
	@Order(3)
	void mongoConnectionPersistsAndReadsAuditLogs() {
		String entityId = UUID.randomUUID().toString();
		AuditLog auditLog = auditLogRepository.save(new AuditLog(
				"TEST_EVENT",
				entityId,
				"test-actor",
				Map.of("test", "true")
		));
		try {
			var results = auditLogRepository.findByEntityIdOrderByTimestampDesc(entityId);
			assertFalse(results.isEmpty());
			assertEquals(auditLog.getId(), results.get(0).getId());
		} finally {
			auditLogRepository.deleteById(auditLog.getId());
		}
	}
}

