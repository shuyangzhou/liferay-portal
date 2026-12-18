/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.ChainableMethodAdvice;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.exception.NoSuchModelException;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.exception.SystemException;
import com.liferay.portal.kernel.model.GroupedModel;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.model.ShardedModel;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.PersistedModelLocalService;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.security.permission.SimplePermissionChecker;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.Serializable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;

/**
 * @author Shuyang Zhou
 */
public class ArgumentValidationAdviceTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		_permissionChecker = PermissionThreadLocal.getPermissionChecker();

		PermissionThreadLocal.setPermissionChecker(
			new SimplePermissionChecker() {

				@Override
				public long getCompanyId() {
					return _COMPANY_ID;
				}

				@Override
				public boolean isOmniadmin() {
					return _omniadmin;
				}

			});

		BundleContext bundleContext = SystemBundleUtil.getBundleContext();

		_serviceRegistration = bundleContext.registerService(
			PersistedModelLocalService.class,
			new PersistedModelLocalService() {

				@Override
				public PersistedModel deletePersistedModel(
					PersistedModel persistedModel) {

					throw new UnsupportedOperationException();
				}

				@Override
				public PersistedModel fetchPersistedModel(
					Serializable primaryKeyObj) {

					return _persistedModels.get(primaryKeyObj);
				}

				@Override
				public PersistedModel getPersistedModel(
						Serializable primaryKeyObj)
					throws NoSuchModelException {

					PersistedModel persistedModel = _persistedModels.get(
						primaryKeyObj);

					if (persistedModel == null) {
						throw new NoSuchModelException();
					}

					return persistedModel;
				}

			},
			MapUtil.singletonDictionary(
				"model.class.name", TestModel.class.getName()));
	}

	@After
	public void tearDown() {
		PermissionThreadLocal.setPermissionChecker(_permissionChecker);

		_serviceRegistration.unregister();
	}

	@Test
	public void testCreateMethodContext() throws Exception {
		ArgumentValidationAdvice argumentValidationAdvice =
			new ArgumentValidationAdvice();
		TestService testService = new TestServiceImpl();

		Assert.assertThrows(
			IllegalStateException.class,
			() -> argumentValidationAdvice.createMethodContext(
				testService,
				TestService.class.getMethod(
					"getUnscopedGroupValue", long.class),
				Collections.emptyMap()));
		Assert.assertNull(
			argumentValidationAdvice.createMethodContext(
				testService,
				TestService.class.getMethod("getValue", long.class),
				Collections.emptyMap()));
		Assert.assertNotNull(
			argumentValidationAdvice.createMethodContext(
				testService,
				TestService.class.getMethod("getValue", long.class, long.class),
				Collections.emptyMap()));
	}

	@Test
	public void testInvoke() throws Exception {
		TestService testService = _createTestService();

		Assert.assertEquals(3, testService.getValue(_COMPANY_ID, 3));

		PrincipalException principalException = Assert.assertThrows(
			PrincipalException.class,
			() -> testService.getValue(_COMPANY_ID + 1, 3));

		Assert.assertEquals(
			StringBundler.concat(
				"Company ", _COMPANY_ID + 1, " is not the current company ",
				_COMPANY_ID),
			principalException.getMessage());

		Assert.assertEquals(6, testService.getValue(6));

		Assert.assertEquals(3, testService.getUncheckedValue(_COMPANY_ID, 3));

		SystemException systemException = Assert.assertThrows(
			SystemException.class,
			() -> testService.getUncheckedValue(_COMPANY_ID + 1, 3));

		Throwable throwable = systemException.getCause();

		Assert.assertSame(PrincipalException.class, throwable.getClass());
	}

	@Test
	public void testInvokeGroupScope() throws Exception {
		long groupId = RandomTestUtil.randomLong();

		long primaryKey = _addTestModel(groupId);

		TestService testService = _createTestService();

		Assert.assertEquals(
			primaryKey, testService.getGroupValue(groupId, primaryKey));

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> testService.getGroupValue(groupId + 1, primaryKey));
	}

	@Test
	public void testInvokeModelLookup() throws Exception {
		long primaryKey = _addTestModel(RandomTestUtil.randomLong());

		TestService testService = _createTestService();

		Assert.assertEquals(primaryKey, testService.fetchValue(primaryKey));
		Assert.assertEquals(primaryKey, testService.getModelValue(primaryKey));

		long missingPrimaryKey = RandomTestUtil.randomLong();

		Assert.assertEquals(
			missingPrimaryKey, testService.fetchValue(missingPrimaryKey));

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> testService.getModelValue(missingPrimaryKey));
	}

	@Test
	public void testInvokeOmniadmin() throws Exception {
		TestService testService = _createTestService();

		_omniadmin = true;

		Assert.assertEquals(
			3, testService.getOmniadminValue(_COMPANY_ID + 1, 3));

		_omniadmin = false;

		Assert.assertThrows(
			PrincipalException.class,
			() -> testService.getOmniadminValue(_COMPANY_ID + 1, 3));
	}

	private long _addTestModel(long groupId) {
		long primaryKey = RandomTestUtil.randomLong();

		_persistedModels.put(
			primaryKey,
			(PersistedModel)ProxyUtil.newProxyInstance(
				ArgumentValidationAdviceTest.class.getClassLoader(),
				new Class<?>[] {
					GroupedModel.class, PersistedModel.class, ShardedModel.class
				},
				(proxy, method, arguments) -> {
					String methodName = method.getName();

					if (methodName.equals("getCompanyId")) {
						return _COMPANY_ID;
					}

					if (methodName.equals("getGroupId")) {
						return groupId;
					}

					throw new UnsupportedOperationException(methodName);
				}));

		return primaryKey;
	}

	private TestService _createTestService() {
		return (TestService)ProxyUtil.newProxyInstance(
			ArgumentValidationAdviceTest.class.getClassLoader(),
			new Class<?>[] {TestService.class},
			new AopInvocationHandler(
				new TestServiceImpl(),
				new ChainableMethodAdvice[] {new ArgumentValidationAdvice()},
				null));
	}

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private boolean _omniadmin;
	private PermissionChecker _permissionChecker;
	private final Map<Serializable, PersistedModel> _persistedModels =
		new HashMap<>();
	private ServiceRegistration<?> _serviceRegistration;

	private static class TestServiceImpl implements TestService {

		@Override
		public long fetchValue(long primaryKey) {
			return primaryKey;
		}

		@Override
		public long getGroupValue(long groupId, long primaryKey) {
			return primaryKey;
		}

		@Override
		public long getModelValue(long primaryKey) {
			return primaryKey;
		}

		@Override
		public long getOmniadminValue(long companyId, long value) {
			return value;
		}

		@Override
		public long getUncheckedValue(long companyId, long value) {
			return value;
		}

		@Override
		public long getUnscopedGroupValue(long primaryKey) {
			return primaryKey;
		}

		@Override
		public long getValue(long value) {
			return value;
		}

		@Override
		public long getValue(long companyId, long value) {
			return value;
		}

	}

	private interface TestModel {
	}

	private interface TestService {

		public long fetchValue(
			@InCompany(model = TestModel.class) long primaryKey);

		public long getGroupValue(
				@GroupScope long groupId,
				@InGroup(model = TestModel.class) long primaryKey)
			throws PortalException;

		public long getModelValue(
				@InCompany(model = TestModel.class) long primaryKey)
			throws PortalException;

		public long getOmniadminValue(
				@InCompany(omniadmin = true) long companyId, long value)
			throws PortalException;

		public long getUncheckedValue(@InCompany long companyId, long value);

		public long getUnscopedGroupValue(
			@InGroup(model = TestModel.class) long primaryKey);

		public long getValue(long value);

		public long getValue(@InCompany long companyId, long value)
			throws PortalException;

	}

}