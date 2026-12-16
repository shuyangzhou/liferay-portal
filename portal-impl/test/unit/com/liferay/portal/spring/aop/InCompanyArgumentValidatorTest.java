/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.NoSuchModelException;
import com.liferay.portal.kernel.model.Group;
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

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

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
public class InCompanyArgumentValidatorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() throws Exception {
		_permissionChecker = PermissionThreadLocal.getPermissionChecker();

		PermissionThreadLocal.setPermissionChecker(
			new SimplePermissionChecker() {

				@Override
				public long getCompanyId() {
					return _COMPANY_ID;
				}

			});

		Method method = TestService.class.getMethod(
			"test", long.class, long.class, long.class, long.class, long.class);

		Annotation[][] parameterAnnotations = method.getParameterAnnotations();

		_companyInCompany = (InCompany)parameterAnnotations[0][0];
		_groupInCompany = (InCompany)parameterAnnotations[1][0];
		_inCompany = (InCompany)parameterAnnotations[2][0];
		_fetchInCompany = (InCompany)parameterAnnotations[3][0];
		_getInCompany = (InCompany)parameterAnnotations[4][0];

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
	public void testValidate() throws Exception {
		_testValidate(ModelLookup.FETCH);
		_testValidate(ModelLookup.GET);
	}

	@Test
	public void testValidateCompany() throws Exception {
		_inCompanyArgumentValidator.validate(
			_companyInCompany, _COMPANY_ID, null);

		Assert.assertThrows(
			PrincipalException.class,
			() -> _inCompanyArgumentValidator.validate(
				_companyInCompany, -1L, null));
		Assert.assertThrows(
			PrincipalException.class,
			() -> _inCompanyArgumentValidator.validate(
				_companyInCompany, 0L, null));

		PrincipalException principalException = Assert.assertThrows(
			PrincipalException.class,
			() -> _inCompanyArgumentValidator.validate(
				_companyInCompany, _COMPANY_ID + 1, null));

		Assert.assertEquals(
			StringBundler.concat(
				"Company ", _COMPANY_ID + 1, " is not the current company ",
				_COMPANY_ID),
			principalException.getMessage());
	}

	@Test
	public void testValidateFetch() throws Exception {
		long primaryKey = RandomTestUtil.randomLong();

		_inCompanyArgumentValidator.validate(
			_inCompany, primaryKey,
			_createArgumentValidationContext(ModelLookup.FETCH));
		_inCompanyArgumentValidator.validate(
			_fetchInCompany, primaryKey,
			_createArgumentValidationContext(ModelLookup.GET));
	}

	@Test
	public void testValidateGet() throws Exception {
		long primaryKey = RandomTestUtil.randomLong();

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> _inCompanyArgumentValidator.validate(
				_inCompany, primaryKey,
				_createArgumentValidationContext(ModelLookup.GET)));
		Assert.assertThrows(
			NoSuchModelException.class,
			() -> _inCompanyArgumentValidator.validate(
				_getInCompany, primaryKey,
				_createArgumentValidationContext(ModelLookup.FETCH)));
	}

	@Test
	public void testValidateZeroOrLess() throws Exception {
		_inCompanyArgumentValidator.validate(_groupInCompany, -1L, null);
		_inCompanyArgumentValidator.validate(_groupInCompany, 0L, null);
	}

	private long _addTestModel(long companyId) {
		long primaryKey = RandomTestUtil.randomLong();

		_persistedModels.put(
			primaryKey,
			(PersistedModel)ProxyUtil.newProxyInstance(
				InCompanyArgumentValidatorTest.class.getClassLoader(),
				new Class<?>[] {PersistedModel.class, ShardedModel.class},
				(proxy, method, arguments) -> {
					String methodName = method.getName();

					if (methodName.equals("getCompanyId")) {
						return companyId;
					}

					throw new UnsupportedOperationException(methodName);
				}));

		return primaryKey;
	}

	private ArgumentValidationContext _createArgumentValidationContext(
		ModelLookup modelLookup) {

		return new ArgumentValidationContext() {

			@Override
			public GroupScope getGroupScope() {
				throw new UnsupportedOperationException();
			}

			@Override
			public long getGroupScopeArgument() {
				throw new UnsupportedOperationException();
			}

			@Override
			public ModelLookup getModelLookup(ModelLookup lookup) {
				if (lookup == ModelLookup.METHOD_NAME) {
					return modelLookup;
				}

				return lookup;
			}

		};
	}

	private void _testValidate(ModelLookup modelLookup) throws Exception {
		long primaryKey = _addTestModel(_COMPANY_ID);
		long otherCompanyPrimaryKey = _addTestModel(_COMPANY_ID + 1);

		ArgumentValidationContext argumentValidationContext =
			_createArgumentValidationContext(modelLookup);

		_inCompanyArgumentValidator.validate(
			_inCompany, primaryKey, argumentValidationContext);

		PrincipalException principalException = Assert.assertThrows(
			PrincipalException.class,
			() -> _inCompanyArgumentValidator.validate(
				_inCompany, otherCompanyPrimaryKey, argumentValidationContext));

		Assert.assertEquals(
			StringBundler.concat(
				"No ", TestModel.class.getName(), " exists with the primary ",
				"key ", otherCompanyPrimaryKey, " in company ", _COMPANY_ID),
			principalException.getMessage());
	}

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private InCompany _companyInCompany;
	private InCompany _fetchInCompany;
	private InCompany _getInCompany;
	private InCompany _groupInCompany;
	private InCompany _inCompany;
	private final InCompanyArgumentValidator _inCompanyArgumentValidator =
		new InCompanyArgumentValidator();
	private PermissionChecker _permissionChecker;
	private final Map<Serializable, PersistedModel> _persistedModels =
		new HashMap<>();
	private ServiceRegistration<?> _serviceRegistration;

	private interface TestModel {
	}

	private interface TestService {

		public void test(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId,
			@InCompany(model = TestModel.class) long primaryKey,
			@InCompany(lookup = ModelLookup.FETCH, model = TestModel.class) long
				fetchPrimaryKey,
			@InCompany(lookup = ModelLookup.GET, model = TestModel.class) long
				getPrimaryKey);

	}

}