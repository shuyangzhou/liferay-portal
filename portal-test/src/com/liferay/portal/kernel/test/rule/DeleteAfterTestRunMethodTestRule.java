/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.test.rule;

import com.liferay.petra.lang.SafeCloseable;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.LayoutPrototype;
import com.liferay.portal.kernel.model.LayoutSetPrototype;
import com.liferay.portal.kernel.model.Organization;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.model.UserGroup;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;
import com.liferay.portal.kernel.service.PersistedModelLocalService;
import com.liferay.portal.kernel.test.context.ContextUserReplace;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.service.PersistedModelLocalServiceRegistryUtil;

import java.lang.reflect.Field;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;

import org.junit.runner.Description;

/**
 * @author Shuyang Zhou
 */
public class DeleteAfterTestRunMethodTestRule extends MethodTestRule<Void> {

	public static final DeleteAfterTestRunMethodTestRule INSTANCE =
		new DeleteAfterTestRunMethodTestRule();

	@Override
	public void afterMethod(Description description, Void v, Object target)
		throws Exception {

		Class<?> testClass = description.getTestClass();

		Map<Class<?>, FieldBag> deleteAfterTestRunFieldBags = new HashMap<>();

		while (testClass != null) {
			for (Field field : testClass.getDeclaredFields()) {
				DeleteAfterTestRun deleteAfterTestRun = field.getAnnotation(
					DeleteAfterTestRun.class);

				if (deleteAfterTestRun == null) {
					continue;
				}

				Class<?> fieldClass = field.getType();

				if (PersistedModel.class.isAssignableFrom(fieldClass)) {
					addField(deleteAfterTestRunFieldBags, fieldClass, field);

					continue;
				}

				if (fieldClass.isArray()) {
					if (!PersistedModel.class.isAssignableFrom(
							fieldClass.getComponentType())) {

						throw new IllegalArgumentException(
							StringBundler.concat(
								"Unable to annotate field ", field,
								" because it is not an array of type ",
								PersistedModel.class.getName()));
					}

					addField(
						deleteAfterTestRunFieldBags,
						fieldClass.getComponentType(), field);

					continue;
				}

				if (Collection.class.isAssignableFrom(fieldClass)) {
					field.setAccessible(true);

					Collection<?> collection = (Collection<?>)field.get(target);

					if ((collection == null) || collection.isEmpty()) {
						continue;
					}

					Class<?> collectionType = getCollectionType(collection);

					if (collectionType == null) {
						throw new IllegalArgumentException(
							StringBundler.concat(
								"Unable to annotate field ", field,
								" because it is not a collection of type ",
								PersistedModel.class.getName()));
					}

					addField(
						deleteAfterTestRunFieldBags, collectionType, field);

					continue;
				}

				throw new IllegalArgumentException(
					StringBundler.concat(
						"Unable to annotate field ", field,
						" because it is not type of ",
						PersistedModel.class.getName(),
						" nor an array or collection of ",
						PersistedModel.class.getName()));
			}

			testClass = testClass.getSuperclass();
		}

		if (deleteAfterTestRunFieldBags.isEmpty()) {
			return;
		}

		try (ContextUserReplace contextUserReplace =
				_createContextUserReplace()) {

			_deletePersistedModels(
				deleteAfterTestRunFieldBags.values(), target);

			Set<Map.Entry<Class<?>, FieldBag>> set =
				deleteAfterTestRunFieldBags.entrySet();

			Iterator<Map.Entry<Class<?>, FieldBag>> iterator = set.iterator();

			while (iterator.hasNext()) {
				Map.Entry<Class<?>, FieldBag> entry = iterator.next();

				Class<?> clazz = entry.getKey();

				if (_orderedClasses.contains(clazz)) {
					continue;
				}

				iterator.remove();

				removeField(entry.getValue(), target);
			}

			for (Class<?> clazz : _orderedClasses) {
				FieldBag fieldBag = deleteAfterTestRunFieldBags.remove(clazz);

				if (fieldBag == null) {
					continue;
				}

				removeField(fieldBag, target);
			}
		}
	}

	protected void addField(
		Map<Class<?>, FieldBag> deleteAfterTestRunFieldBags, Class<?> clazz,
		Field field) {

		FieldBag fieldBag = deleteAfterTestRunFieldBags.get(clazz);

		if (fieldBag == null) {
			fieldBag = new FieldBag(clazz);

			deleteAfterTestRunFieldBags.put(clazz, fieldBag);
		}

		field.setAccessible(true);

		fieldBag.addField(field);
	}

	@Override
	protected Void beforeMethod(Description description, Object target) {
		return null;
	}

	protected Class<? extends PersistedModel> getCollectionType(
		Collection<?> collection) {

		Class<? extends PersistedModel> collectionType = null;

		for (Object object : collection) {
			Queue<Class<?>> classes = new LinkedList<>();

			classes.add(object.getClass());

			Class<?> clazz = null;

			while ((clazz = classes.poll()) != null) {
				if (ArrayUtil.contains(
						clazz.getInterfaces(), PersistedModel.class)) {

					if (collectionType == null) {
						collectionType = (Class<? extends PersistedModel>)clazz;
					}
					else if (collectionType != clazz) {
						return null;
					}

					break;
				}

				classes.add(clazz.getSuperclass());

				Collections.addAll(classes, clazz.getInterfaces());
			}
		}

		return collectionType;
	}

	protected void removeField(FieldBag fieldBag, Object instance)
		throws Exception {

		Class<?> fieldClass = fieldBag.getFieldClass();

		PersistedModelLocalService persistedModelLocalService =
			PersistedModelLocalServiceRegistryUtil.
				getPersistedModelLocalService(fieldClass.getName());

		for (Field field : fieldBag.getFields()) {
			for (PersistedModel persistedModel :
					_getPersistedModels(field, instance)) {

				DataGuardTestRuleUtil.smartDelete(
					persistedModelLocalService, fieldClass, persistedModel);
			}

			field.set(instance, null);
		}
	}

	protected static class FieldBag {

		public FieldBag(Class<?> fieldClass) {
			_fieldClass = fieldClass;
		}

		public void addField(Field field) {
			_fields.add(field);
		}

		public Class<?> getFieldClass() {
			return _fieldClass;
		}

		public List<Field> getFields() {
			return _fields;
		}

		private final Class<?> _fieldClass;
		private final List<Field> _fields = new ArrayList<>();

	}

	private DeleteAfterTestRunMethodTestRule() {
	}

	private ContextUserReplace _createContextUserReplace() throws Exception {
		try (SafeCloseable safeCloseable =
				CompanyThreadLocal.setCompanyIdWithSafeCloseable(
					TestPropsValues.getCompanyId())) {

			return new ContextUserReplace(TestPropsValues.getUser());
		}
	}

	private boolean _delete(
		Class<?> modelClass, PersistedModel persistedModel) {

		try {
			DataGuardTestRuleUtil.delete(
				PersistedModelLocalServiceRegistryUtil.
					getPersistedModelLocalService(modelClass.getName()),
				modelClass, persistedModel);

			return true;
		}
		catch (Throwable throwable) {
			if (_log.isDebugEnabled()) {
				_log.debug(throwable);
			}

			return false;
		}
	}

	private void _deletePersistedModels(
			Collection<FieldBag> fieldBags, Object instance)
		throws Exception {

		Map<PersistedModel, Class<?>> modelClasses = new LinkedHashMap<>();

		for (FieldBag fieldBag : fieldBags) {
			Class<?> fieldClass = fieldBag.getFieldClass();

			if (_orderedClasses.contains(fieldClass)) {
				continue;
			}

			for (Field field : fieldBag.getFields()) {
				for (PersistedModel persistedModel :
						_getPersistedModels(field, instance)) {

					modelClasses.put(persistedModel, fieldClass);
				}
			}
		}

		Set<Map.Entry<PersistedModel, Class<?>>> set = modelClasses.entrySet();

		boolean deleted = true;

		while (deleted) {
			deleted = set.removeIf(
				entry -> _delete(entry.getValue(), entry.getKey()));
		}
	}

	private Collection<? extends PersistedModel> _getPersistedModels(
			Field field, Object instance)
		throws Exception {

		Object object = field.get(instance);

		if (object == null) {
			return Collections.emptyList();
		}

		if (object instanceof Collection<?> collection) {
			return (Collection<? extends PersistedModel>)collection;
		}

		if (object instanceof PersistedModel[] persistedModels) {
			return ListUtil.filter(
				Arrays.asList(persistedModels), Objects::nonNull);
		}

		return Collections.singletonList((PersistedModel)object);
	}

	private static final Log _log = LogFactoryUtil.getLog(
		DeleteAfterTestRunMethodTestRule.class);

	private static final Set<Class<?>> _orderedClasses = new LinkedHashSet<>(
		Arrays.<Class<?>>asList(
			User.class, Organization.class, Role.class, UserGroup.class,
			Group.class, LayoutPrototype.class, LayoutSetPrototype.class,
			Company.class));

}