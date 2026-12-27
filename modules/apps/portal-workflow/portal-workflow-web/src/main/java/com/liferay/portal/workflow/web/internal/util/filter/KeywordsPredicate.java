/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.web.internal.util.filter;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * @author Marcellus Tavares
 */
public class KeywordsPredicate<T> implements Predicate<T> {

	public KeywordsPredicate(Function<T, String> function, String keywords) {
		_function = function;
		_keywords = keywords;
	}

	@Override
	public boolean test(T t) {
		if (Validator.isNull(_keywords)) {
			return true;
		}

		String delimiter = StringPool.SPACE;

		if (!StringUtil.contains(_keywords, StringPool.SPACE)) {
			delimiter = StringPool.BLANK;
		}

		return StringUtil.containsIgnoreCase(
			_function.apply(t), _keywords, delimiter);
	}

	private final Function<T, String> _function;
	private final String _keywords;

}