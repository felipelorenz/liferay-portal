/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.search.experiences.internal.blueprint.query;

import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.Base64;
import com.liferay.portal.search.query.WrapperQuery;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Felipe Lorenz
 */
public class QueryConverterTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	@TestInfo("LPD-119915")
	public void testToQuery() {
		_assertToQuery(
			JSONUtil.put(
				"terms",
				JSONUtil.put(
					RandomTestUtil.randomString(),
					JSONUtil.put(RandomTestUtil.randomString()))));

		_assertToQuery(
			_getWrapperQueryJSONObject(
				JSONUtil.toString(
					JSONUtil.put(
						"terms",
						JSONUtil.put(
							RandomTestUtil.randomString(),
							JSONUtil.put(RandomTestUtil.randomString()))))));

		_assertToQueryFails(
			JSONUtil.put(
				"more_like_this",
				JSONUtil.put(
					"fields", JSONUtil.put(RandomTestUtil.randomString())
				).put(
					"like",
					JSONUtil.put(
						JSONUtil.put(
							"_id", RandomTestUtil.randomString()
						).put(
							"_index", RandomTestUtil.randomString()
						))
				)));

		_assertToQueryFails(_getTermsLookupJSONObject());

		_assertToQueryFails(
			_getWrapperQueryJSONObject(
				JSONUtil.toString(
					_getWrapperQueryJSONObject(
						JSONUtil.toString(_getTermsLookupJSONObject())))));

		_assertToQueryFails(
			_getWrapperQueryJSONObject(RandomTestUtil.randomString()));
	}

	private void _assertToQuery(JSONObject jsonObject) {
		WrapperQuery wrapperQuery = (WrapperQuery)_queryConverter.toQuery(
			jsonObject);

		Assert.assertEquals(
			JSONUtil.toString(jsonObject), wrapperQuery.toString());
	}

	private void _assertToQueryFails(JSONObject jsonObject) {
		try {
			_queryConverter.toQuery(jsonObject);

			Assert.fail();
		}
		catch (IllegalArgumentException illegalArgumentException) {
		}
	}

	private JSONObject _getTermsLookupJSONObject() {
		return JSONUtil.put(
			"terms",
			JSONUtil.put(
				RandomTestUtil.randomString(),
				JSONUtil.put(
					"id", RandomTestUtil.randomString()
				).put(
					"index", RandomTestUtil.randomString()
				).put(
					"path", RandomTestUtil.randomString()
				)));
	}

	private JSONObject _getWrapperQueryJSONObject(String query) {
		return JSONUtil.put(
			"wrapper", JSONUtil.put("query", Base64.encode(query.getBytes())));
	}

	private final QueryConverter _queryConverter = new QueryConverter();

}