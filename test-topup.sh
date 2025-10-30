#!/bin/bash

# Wallet Topup Test Script
# This script tests the wallet topup endpoint

set -e

BASE_URL="http://localhost:8080/api/v1/wallets"

echo "=========================================="
echo "Wallet Topup Test Script"
echo "=========================================="
echo ""

# Test 1: Health Check
echo "1. Testing health endpoint..."
HEALTH_RESPONSE=$(curl -s ${BASE_URL}/health)
echo "Response: ${HEALTH_RESPONSE}"
echo ""

# Test 2: Single Topup
echo "2. Testing wallet topup..."
TOPUP_RESPONSE=$(curl -s -X POST ${BASE_URL}/topup \
  -H "Content-Type: application/json" \
  -d '{
    "walletId": "wallet-123",
    "amount": 100.50
  }')
echo "Response: ${TOPUP_RESPONSE}"
echo ""

# Test 3: Another Topup
echo "3. Testing another wallet topup..."
TOPUP_RESPONSE_2=$(curl -s -X POST ${BASE_URL}/topup \
  -H "Content-Type: application/json" \
  -d '{
    "walletId": "wallet-456",
    "amount": 250.00
  }')
echo "Response: ${TOPUP_RESPONSE_2}"
echo ""

echo "=========================================="
echo "Tests completed!"
echo "=========================================="
echo ""
echo "Next steps:"
echo "1. Visit http://localhost:8080 to view the Temporal UI"
echo "2. Navigate to the 'default' namespace"
echo "3. Find your workflow executions"
echo "4. Click on a workflow to see its history and details"