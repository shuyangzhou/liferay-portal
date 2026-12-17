/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InGroup;
import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.NoSuchModelException;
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
public class InGroupArgumentValidatorTest {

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
			"test", long.class, long.class, long.class, long.class);

		Annotation[][] parameterAnnotations = method.getParameterAnnotations();

		_fetchInGroup = (InGroup)parameterAnnotations[2][0];
		_getInGroup = (InGroup)parameterAnnotations[3][0];
		_groupScope = (GroupScope)parameterAnnotations[0][0];
		_inGroup = (InGroup)parameterAnnotations[1][0];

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
	public void testValidateFetch() throws Exception {
		long primaryKey = RandomTestUtil.randomLong();

		_inGroupArgumentValidator.validate(
			_inGroup, primaryKey,
			_createArgumentValidationContext(
				RandomTestUtil.randomLong(), ModelLookup.FETCH));
		_inGroupArgumentValidator.validate(
			_fetchInGroup, primaryKey,
			_createArgumentValidationContext(
				RandomTestUtil.randomLong(), ModelLookup.GET));
	}

	@Test
	public void testValidateFetchGroupScopeZeroOrLess() throws Exception {
		_testValidateFetchGroupScopeZeroOrLess(-1);
		_testValidateFetchGroupScopeZeroOrLess(0);
	}

	@Test
	public void testValidateGet() throws Exception {
		long primaryKey = RandomTestUtil.randomLong();

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> _inGroupArgumentValidator.validate(
				_inGroup, primaryKey,
				_createArgumentValidationContext(
					RandomTestUtil.randomLong(), ModelLookup.GET)));
		Assert.assertThrows(
			NoSuchModelException.class,
			() -> _inGroupArgumentValidator.validate(
				_getInGroup, primaryKey,
				_createArgumentValidationContext(
					RandomTestUtil.randomLong(), ModelLookup.FETCH)));
	}

	@Test
	public void testValidateGetGroupScopeZeroOrLess() throws Exception {
		_testValidateGetGroupScopeZeroOrLess(-1);
		_testValidateGetGroupScopeZeroOrLess(0);
	}

	@Test
	public void testValidateZeroOrLess() throws Exception {
		_testValidateZeroOrLess(ModelLookup.FETCH);
		_testValidateZeroOrLess(ModelLookup.GET);
	}

	private long _addTestModel(long companyId, long groupId) {
		long primaryKey = RandomTestUtil.randomLong();

		_persistedModels.put(
			primaryKey,
			(PersistedModel)ProxyUtil.newProxyInstance(
				InGroupArgumentValidatorTest.class.getClassLoader(),
				new Class<?>[] {
					GroupedModel.class, PersistedModel.class, ShardedModel.class
				},
				(proxy, method, arguments) -> {
					String methodName = method.getName();

					if (methodName.equals("getCompanyId")) {
						return companyId;
					}

					if (methodName.equals("getGroupId")) {
						return groupId;
					}

					throw new UnsupportedOperationException(methodName);
				}));

		return primaryKey;
	}

	private ArgumentValidationContext _createArgumentValidationContext(
		long groupId, ModelLookup modelLookup) {

		return new ArgumentValidationContext() {

			@Override
			public GroupScope getGroupScope() {
				return _groupScope;
			}

			@Override
			public long getGroupScopeArgument() {
				return groupId;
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
		long groupId = RandomTestUtil.randomLong();

		long primaryKey = _addTestModel(_COMPANY_ID, groupId);

		_inGroupArgumentValidator.validate(
			_inGroup, primaryKey,
			_createArgumentValidationContext(groupId, modelLookup));

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> _inGroupArgumentValidator.validate(
				_inGroup, primaryKey,
				_createArgumentValidationContext(groupId + 1, modelLookup)));
	}

	private void _testValidateFetchGroupScopeZeroOrLess(long groupId)
		throws Exception {

		long otherCompanyPrimaryKey = _addTestModel(_COMPANY_ID + 1, 0);
		long primaryKey = _addTestModel(
			_COMPANY_ID, RandomTestUtil.randomLong());

		ArgumentValidationContext argumentValidationContext =
			_createArgumentValidationContext(groupId, ModelLookup.FETCH);

		_inGroupArgumentValidator.validate(
			_inGroup, primaryKey, argumentValidationContext);

		PrincipalException principalException = Assert.assertThrows(
			PrincipalException.class,
			() -> _inGroupArgumentValidator.validate(
				_inGroup, otherCompanyPrimaryKey, argumentValidationContext));

		Assert.assertEquals(
			StringBundler.concat(
				"No ", TestModel.class.getName(), " exists with the primary ",
				"key ", otherCompanyPrimaryKey, " in company ", _COMPANY_ID),
			principalException.getMessage());
	}

	private void _testValidateGetGroupScopeZeroOrLess(long groupId)
		throws Exception {

		long primaryKey = _addTestModel(
			_COMPANY_ID, RandomTestUtil.randomLong());

		ArgumentValidationContext argumentValidationContext =
			_createArgumentValidationContext(groupId, ModelLookup.GET);

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> _inGroupArgumentValidator.validate(
				_inGroup, primaryKey, argumentValidationContext));

		_inGroupArgumentValidator.validate(
			_inGroup, _addTestModel(_COMPANY_ID, groupId),
			argumentValidationContext);

		long otherCompanyPrimaryKey = _addTestModel(_COMPANY_ID + 1, groupId);

		Assert.assertThrows(
			PrincipalException.class,
			() -> _inGroupArgumentValidator.validate(
				_inGroup, otherCompanyPrimaryKey, argumentValidationContext));
	}

	private void _testValidateZeroOrLess(ModelLookup modelLookup)
		throws Exception {

		ArgumentValidationContext argumentValidationContext =
			_createArgumentValidationContext(
				RandomTestUtil.randomLong(), modelLookup);

		_inGroupArgumentValidator.validate(
			_inGroup, -1L, argumentValidationContext);
		_inGroupArgumentValidator.validate(
			_inGroup, 0L, argumentValidationContext);
	}

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private InGroup _fetchInGroup;
	private InGroup _getInGroup;
	private GroupScope _groupScope;
	private InGroup _inGroup;
	private final InGroupArgumentValidator _inGroupArgumentValidator =
		new InGroupArgumentValidator();
	private PermissionChecker _permissionChecker;
	private final Map<Serializable, PersistedModel> _persistedModels =
		new HashMap<>();
	private ServiceRegistration<?> _serviceRegistration;

	private interface TestModel {
	}

	private interface TestService {

		public void test(
			@GroupScope long groupId,
			@InGroup(model = TestModel.class) long primaryKey,
			@InGroup(lookup = ModelLookup.FETCH, model = TestModel.class) long
				fetchPrimaryKey,
			@InGroup(lookup = ModelLookup.GET, model = TestModel.class) long
				getPrimaryKey);

	}

}